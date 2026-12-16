import { useEffect, useMemo, useRef } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import { useSelector } from "react-redux";
import { server } from "./contants/config";
import { SocketContext } from "./socketContext";
import {
  ALERT,
  CHAT_JOINED,
  CHAT_LEAVED,
  MESSAGE_PINNED,
  MESSAGE_UNPINNED,
  NEW_MESSAGE,
  NEW_MESSAGE_ALERT,
  NEW_REQUEST,
  ONLINEUSER,
  REFETCH_CHATS,
  START_TYPING,
  STOP_TYPING,
} from "./contants/event";

const safeJsonParse = (body) => {
  if (!body) return {};
  try {
    return JSON.parse(body);
  } catch {
    return {};
  }
};

const SocketProvider = ({ children }) => {
  const { user } = useSelector((state) => state.auth);
  const listenersRef = useRef(new Map());
  const clientRef = useRef(null);
  const pendingRef = useRef([]);

  const dispatchEvent = (event, payload) => {
    const handlers = listenersRef.current.get(event);
    if (!handlers) return;
    handlers.forEach((handler) => handler(payload));
  };

  useEffect(() => {
    if (!user) return undefined;

    const client = new Client({
      webSocketFactory: () =>
        new SockJS(`${server}/ws`, null, {
          transports: ["websocket", "xhr-streaming", "xhr-polling"],
          transportOptions: {
            "xhr-streaming": { withCredentials: true },
            "xhr-polling": { withCredentials: true },
          },
        }),
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        client.subscribe("/topic/online-users", (frame) => {
          dispatchEvent(ONLINEUSER, safeJsonParse(frame.body));
        });
        client.subscribe("/user/queue/online", (frame) => {
          dispatchEvent(ONLINEUSER, safeJsonParse(frame.body));
        });
        client.subscribe("/user/queue/messages", (frame) => {
          dispatchEvent(NEW_MESSAGE, safeJsonParse(frame.body));
        });
        client.subscribe("/user/queue/alerts", (frame) => {
          dispatchEvent(NEW_MESSAGE_ALERT, safeJsonParse(frame.body));
        });
        client.subscribe("/user/queue/requests", (frame) => {
          dispatchEvent(NEW_REQUEST, safeJsonParse(frame.body));
        });
        client.subscribe("/user/queue/refetch", (frame) => {
          dispatchEvent(REFETCH_CHATS, safeJsonParse(frame.body));
        });
        client.subscribe("/user/queue/system-alert", (frame) => {
          dispatchEvent(ALERT, safeJsonParse(frame.body));
        });
        client.subscribe("/user/queue/pins", (frame) => {
          const data = safeJsonParse(frame.body);
          if (data?.pinnedMessage) {
            dispatchEvent(MESSAGE_PINNED, data);
          } else {
            dispatchEvent(MESSAGE_UNPINNED, data);
          }
        });
        client.subscribe("/user/queue/typing", (frame) => {
          const data = safeJsonParse(frame.body);
          dispatchEvent(data?.typing ? START_TYPING : STOP_TYPING, data);
        });

        while (pendingRef.current.length > 0 && client.connected) {
          const item = pendingRef.current.shift();
          client.publish(item);
        }
      },
      onStompError: (frame) => {
        console.error("STOMP broker error:", frame.headers["message"]);
      },
    });

    clientRef.current = client;
    client.activate();

    return () => {
      pendingRef.current = [];
      clientRef.current = null;
      client.deactivate();
    };
  }, [user]);

  const socketAdapter = useMemo(
    () => ({
      on: (event, handler) => {
        if (!listenersRef.current.has(event)) {
          listenersRef.current.set(event, new Set());
        }
        listenersRef.current.get(event).add(handler);
      },
      off: (event, handler) => {
        const set = listenersRef.current.get(event);
        if (set) {
          set.delete(handler);
        }
      },
      emit: (event, payload) => {
        let messageSpec = null;

        if (event === NEW_MESSAGE && payload?.chatId) {
          messageSpec = {
            destination: "/app/chat.send",
            body: JSON.stringify({
              chatId: Number(payload.chatId),
              message: payload.message,
            }),
          };
        } else if (event === START_TYPING && payload?.chatId) {
          messageSpec = {
            destination: "/app/chat.typing.start",
            body: JSON.stringify({ chatId: Number(payload.chatId) }),
          };
        } else if (event === STOP_TYPING && payload?.chatId) {
          messageSpec = {
            destination: "/app/chat.typing.stop",
            body: JSON.stringify({ chatId: Number(payload.chatId) }),
          };
        } else if (event === CHAT_JOINED && payload?.chatId) {
          messageSpec = {
            destination: "/app/chat.join",
            body: JSON.stringify({ chatId: Number(payload.chatId) }),
          };
        } else if (event === CHAT_LEAVED && payload?.chatId) {
          messageSpec = {
            destination: "/app/chat.leave",
            body: JSON.stringify({ chatId: Number(payload.chatId) }),
          };
        }

        if (!messageSpec) return;

        const client = clientRef.current;
        if (client && client.connected) {
          client.publish(messageSpec);
        } else {
          pendingRef.current.push(messageSpec);
        }
      },
    }),
    [],
  );

  return (
    <SocketContext.Provider value={socketAdapter}>
      {children}
    </SocketContext.Provider>
  );
};

export { SocketProvider };
