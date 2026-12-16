import {
  Box,
  Button,
  Chip,
  Collapse,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  IconButton,
  InputAdornment,
  List,
  ListItemButton,
  ListItemText,
  Paper,
  Skeleton,
  Stack,
  TextField,
  Tooltip,
  Typography,
} from "@mui/material";
import Applayout from "../componenets/layout/Applayout.jsx";
import { Fragment, useCallback, useEffect, useMemo, useRef, useState } from "react";
import {
  AttachFile as AttachFileIcon,
  ChatBubbleOutline as ChatBubbleOutlineIcon,
  ChevronLeft as ChevronLeftIcon,
  ChevronRight as ChevronRightIcon,
  Close as CloseIcon,
  Key as KeyIcon,
  Lock as LockIcon,
  PushPin as PushPinIcon,
  Search as SearchIcon,
  Send as SendIcon,
} from "@mui/icons-material";
import { InputBox } from "../componenets/styled/StyledComponent.jsx";
import FileMenu from "../componenets/Dialog/FileMenu.jsx";
import MessageComponent from "../componenets/shared/MessageComponent.jsx";
import { useSocket } from "../socketContext.js";
import {
  ALERT,
  CHAT_JOINED,
  CHAT_LEAVED,
  MESSAGE_PINNED,
  MESSAGE_UNPINNED,
  NEW_MESSAGE,
  START_TYPING,
  STOP_TYPING,
} from "../contants/event.js";
import {
  useGetChatDetailsQuery,
  useGetMyMessagesQuery,
  useGetPinnedMessagesQuery,
  useLazyGetMessageContextQuery,
  useLazySearchChatMessagesQuery,
  usePinMessageMutation,
  useUnpinMessageMutation,
} from "../redux/api/api.js";
import { useErrors, useSocketEvents } from "../hooks/hook.jsx";
import { useInfiniteScrollTop } from "6pp";
import { useDispatch } from "react-redux";
import { setIsFileMenu } from "../redux/reducer/msc.js";
import { removeNewMessageAlert } from "../redux/reducer/chat.js";
import { TypingLoader } from "../componenets/layout/Loaders.jsx";
import { useNavigate, useSearchParams } from "react-router-dom";
import AvatarCard from "../componenets/shared/AvatarCard.jsx";
import toast from "react-hot-toast";
import {
  decryptDirectMessage,
  encryptDirectMessage,
  getDirectChatKey,
  isEncryptedPayload,
  setDirectChatKey,
} from "../utils/crypto.js";

const Chat = ({ chatId, user, selectedChat }) => {
  const containerRef = useRef(null);
  const bottomRef = useRef(null);
  const messageRefs = useRef({});

  const socket = useSocket();
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  const [message, setMessage] = useState("");
  const [messages, setMessages] = useState([]);
  const [page, setPage] = useState(1);
  const [fileMenuAnchor, setFileMenuAnchor] = useState(null);

  const [iAmTyping, setIAmTyping] = useState(false);
  const [userTyping, setUserTyping] = useState(false);
  const typingTimeOut = useRef(null);

  // Direct-Chat E2EE state
  const [directChatKey, setDirectChatKeyState] = useState(() =>
    getDirectChatKey(chatId),
  );
  const [keyDialogOpen, setKeyDialogOpen] = useState(false);
  const [keyInput, setKeyInput] = useState("");
  const [decryptedMap, setDecryptedMap] = useState({});

  // Pin & In-Chat Search state
  const [pinnedMessages, setPinnedMessages] = useState([]);
  const [pinIndex, setPinIndex] = useState(0);
  const [searchOpen, setSearchOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");
  const [searchResults, setSearchResults] = useState([]);
  const [highlightedMessageId, setHighlightedMessageId] = useState(null);
  const [pendingJumpId, setPendingJumpId] = useState(null);

  const chatDetails = useGetChatDetailsQuery({ chatId }, { skip: !chatId });
  const oldMessagesChunk = useGetMyMessagesQuery({ chatId, page });
  const pinnedQuery = useGetPinnedMessagesQuery(chatId, { skip: !chatId });
  const [pinMessageMut] = usePinMessageMutation();
  const [unpinMessageMut] = useUnpinMessageMutation();
  const [triggerChatSearch, { isFetching: isSearching }] =
    useLazySearchChatMessagesQuery();
  const [triggerMessageContext] = useLazyGetMessageContextQuery();

  const totalPage = oldMessagesChunk?.data?.totalPages;
  const newData = oldMessagesChunk?.data?.messages;

  const { data: oldMessages, setData: setOldMessages } = useInfiniteScrollTop(
    containerRef,
    totalPage,
    page,
    setPage,
    newData,
  );

  const errors = [
    { isError: chatDetails.isError, error: chatDetails.error },
    { isError: oldMessagesChunk.isError, error: oldMessagesChunk.error },
  ];

  const isGroupChat = Boolean(
    selectedChat?.groupChat ?? chatDetails?.data?.chat?.groupChat,
  );
  const members = chatDetails?.data?.chat?.members;

  useEffect(() => {
    setDirectChatKeyState(getDirectChatKey(chatId));
    setDecryptedMap({});
    setSearchOpen(false);
    setSearchQuery("");
    setSearchResults([]);
    setPinIndex(0);
  }, [chatId]);

  useEffect(() => {
    if (pinnedQuery.data?.pinnedMessages) {
      setPinnedMessages(pinnedQuery.data.pinnedMessages);
      setPinIndex(0);
    }
  }, [pinnedQuery.data]);

  const allMessages = useMemo(
    () => [...oldMessages, ...messages],
    [oldMessages, messages],
  );

  // Decrypt ENC:... payloads in messages and pinned previews
  useEffect(() => {
    let cancelled = false;
    const rawItems = [
      ...allMessages.map((m) => m?.content),
      ...pinnedMessages.map((p) => p?.content),
    ].filter((c) => isEncryptedPayload(c));

    if (rawItems.length === 0) return undefined;

    const uniqueCiphertexts = [...new Set(rawItems)];
    Promise.all(
      uniqueCiphertexts.map(async (cipher) => {
        const res = await decryptDirectMessage(cipher, directChatKey);
        return [cipher, res.text];
      }),
    ).then((entries) => {
      if (cancelled) return;
      setDecryptedMap((prev) => ({
        ...prev,
        ...Object.fromEntries(entries),
      }));
    });

    return () => {
      cancelled = true;
    };
  }, [allMessages, pinnedMessages, directChatKey]);

  const resolveDisplayContent = useCallback(
    (rawContent) => {
      if (!isEncryptedPayload(rawContent)) return rawContent;
      return (
        decryptedMap[rawContent] ||
        (directChatKey
          ? "Decrypting..."
          : "🔒 [Encrypted message - Direct-chat key required]")
      );
    },
    [decryptedMap, directChatKey],
  );

  const attatchFileMEnuHanlder = (e) => {
    dispatch(setIsFileMenu(true));
    setFileMenuAnchor(e.currentTarget);
  };

  const messageOnChangeHandler = (e) => {
    setMessage(e.target.value);

    if (!iAmTyping) {
      socket.emit(START_TYPING, { members, chatId });
      setIAmTyping(true);
    }

    if (typingTimeOut.current) clearTimeout(typingTimeOut.current);

    typingTimeOut.current = setTimeout(() => {
      setIAmTyping(false);
      socket.emit(STOP_TYPING, { members, chatId });
    }, 2000);
  };

  const submitHandler = async (e) => {
    e.preventDefault();
    if (!message.trim()) return;

    try {
      let outbound = message;
      if (!isGroupChat && directChatKey) {
        outbound = await encryptDirectMessage(message, directChatKey);
      }
      socket.emit(NEW_MESSAGE, { chatId, message: outbound, members });
      setMessage("");
    } catch (err) {
      toast.error(err?.message || "Failed to encrypt message");
    }
  };

  useEffect(() => {
    const currentUserId = user?.id ?? user?._id;
    dispatch(removeNewMessageAlert(chatId));
    socket.emit(CHAT_JOINED, { chatId, userId: currentUserId, members });
    return () => {
      setMessage("");
      setMessages([]);
      setOldMessages([]);
      setPage(1);
      socket.emit(CHAT_LEAVED, { chatId, userId: currentUserId, members });
    };
  }, [chatId, dispatch, members, setOldMessages, socket, user?.id, user?._id]);

  useEffect(() => {
    if (bottomRef.current && !pendingJumpId && !highlightedMessageId) {
      bottomRef.current.scrollIntoView({ behavior: "smooth" });
    }
  }, [messages, pendingJumpId, highlightedMessageId]);

  useEffect(() => {
    if (chatDetails.isError) return navigate("/");
    return undefined;
  }, [chatDetails.isError, navigate]);

  const newMessagesHandler = useCallback(
    (data) => {
      if (String(data.chatId) !== String(chatId)) return;
      setMessages((prev) => [...prev, data.message]);
    },
    [chatId],
  );

  const startTypingListener = useCallback(
    (data) => {
      if (String(data.chatId) !== String(chatId)) return;
      setUserTyping(true);
    },
    [chatId],
  );

  const stopTypingListener = useCallback(
    (data) => {
      if (String(data.chatId) !== String(chatId)) return;
      setUserTyping(false);
    },
    [chatId],
  );

  const newAlertListener = useCallback(
    (data) => {
      if (String(data.chatId) !== String(chatId)) return;
      const messageForAlert = {
        content: data.message,
        sender: {
          id: "system",
          name: "Admin",
        },
        chat: chatId,
        isSystemAlert: true,
        createdAt: new Date().toISOString(),
      };
      setMessages((prev) => [...prev, messageForAlert]);
    },
    [chatId],
  );

  const messagePinnedListener = useCallback(
    (data) => {
      if (String(data.chatId) !== String(chatId) || !data.pinnedMessage) return;
      setPinnedMessages((prev) => {
        const exists = prev.some(
          (p) => String(p.messageId) === String(data.pinnedMessage.messageId),
        );
        return exists ? prev : [data.pinnedMessage, ...prev];
      });
      setPinIndex(0);
    },
    [chatId],
  );

  const messageUnpinnedListener = useCallback(
    (data) => {
      if (String(data.chatId) !== String(chatId)) return;
      setPinnedMessages((prev) =>
        prev.filter((p) => String(p.messageId) !== String(data.messageId)),
      );
      setPinIndex(0);
    },
    [chatId],
  );

  const eventArr = {
    [ALERT]: newAlertListener,
    [NEW_MESSAGE]: newMessagesHandler,
    [START_TYPING]: startTypingListener,
    [STOP_TYPING]: stopTypingListener,
    [MESSAGE_PINNED]: messagePinnedListener,
    [MESSAGE_UNPINNED]: messageUnpinnedListener,
  };

  useSocketEvents(socket, eventArr);
  useErrors(errors);

  const jumpToMessage = useCallback(
    async (targetMessageId) => {
      const targetKey = String(targetMessageId);
      const alreadyLoaded = allMessages.some(
        (m) => String(m.id ?? m._id) === targetKey,
      );

      if (alreadyLoaded) {
        setPendingJumpId(targetKey);
        return;
      }

      try {
        const res = await triggerMessageContext({
          chatId,
          messageId: targetMessageId,
          limit: 20,
        }).unwrap();
        setOldMessages(res.messages || []);
        setMessages([]);
        setPage(res.page || 1);
        setPendingJumpId(String(res.targetMessageId ?? targetMessageId));
      } catch (err) {
        toast.error(err?.data?.message || "Could not jump to message");
      }
    },
    [allMessages, chatId, setOldMessages, triggerMessageContext],
  );

  // Scroll & pulse highlight once target message DOM node is rendered
  useEffect(() => {
    if (!pendingJumpId) return undefined;
    const node = messageRefs.current[pendingJumpId];
    if (!node) return undefined;

    node.scrollIntoView({ behavior: "smooth", block: "center" });
    setHighlightedMessageId(pendingJumpId);
    setPendingJumpId(null);

    const timer = setTimeout(() => {
      setHighlightedMessageId(null);
    }, 2500);

    return () => clearTimeout(timer);
  }, [pendingJumpId, allMessages]);

  // Handle ?jumpTo=<messageId> from Global Search
  useEffect(() => {
    const jumpParam = searchParams.get("jumpTo");
    if (!jumpParam || !chatId) return;
    jumpToMessage(jumpParam);
    searchParams.delete("jumpTo");
    setSearchParams(searchParams, { replace: true });
  }, [chatId, jumpToMessage, searchParams, setSearchParams]);

  const handleTogglePin = useCallback(
    async (messageId, currentlyPinned) => {
      try {
        if (currentlyPinned) {
          await unpinMessageMut({ chatId, messageId }).unwrap();
          toast.success("Message unpinned");
        } else {
          await pinMessageMut({ chatId, messageId }).unwrap();
          toast.success("Message pinned");
        }
      } catch (err) {
        toast.error(err?.data?.message || "Pin action failed");
      }
    },
    [chatId, pinMessageMut, unpinMessageMut],
  );

  // In-chat hybrid + local E2EE search
  useEffect(() => {
    if (!searchOpen) return undefined;
    const trimmed = searchQuery.trim();
    if (!trimmed) {
      setSearchResults([]);
      return undefined;
    }

    const timer = setTimeout(async () => {
      const lower = trimmed.toLowerCase();
      const localMatches =
        !isGroupChat && directChatKey
          ? allMessages
              .filter((m) => isEncryptedPayload(m.content))
              .map((m) => ({
                ...m,
                decryptedText: resolveDisplayContent(m.content),
              }))
              .filter(
                (m) =>
                  typeof m.decryptedText === "string" &&
                  !m.decryptedText.startsWith("🔒") &&
                  m.decryptedText.toLowerCase().includes(lower),
              )
          : [];

      try {
        const res = await triggerChatSearch({
          chatId,
          q: trimmed,
          page: 1,
          limit: 20,
        }).unwrap();
        const serverMatches = res?.messages || [];
        const merged = [...localMatches, ...serverMatches];
        const seen = new Set();
        setSearchResults(
          merged.filter((item) => {
            const key = String(item.id ?? item._id);
            if (seen.has(key)) return false;
            seen.add(key);
            return true;
          }),
        );
      } catch {
        setSearchResults(localMatches);
      }
    }, 350);

    return () => clearTimeout(timer);
  }, [
    searchOpen,
    searchQuery,
    chatId,
    isGroupChat,
    directChatKey,
    allMessages,
    resolveDisplayContent,
    triggerChatSearch,
  ]);

  const handleOpenKeyDialog = () => {
    setKeyInput(directChatKey);
    setKeyDialogOpen(true);
  };

  const handleSaveKey = () => {
    setDirectChatKey(chatId, keyInput);
    const updated = getDirectChatKey(chatId);
    setDirectChatKeyState(updated);
    setDecryptedMap({});
    setKeyDialogOpen(false);
    toast.success(
      updated ? "Direct-chat E2EE key saved" : "Direct-chat E2EE key cleared",
    );
  };

  const pinnedIdSet = useMemo(
    () => new Set(pinnedMessages.map((p) => String(p.messageId))),
    [pinnedMessages],
  );

  const safePinIndex =
    pinnedMessages.length > 0 ? pinIndex % pinnedMessages.length : 0;
  const activePin = pinnedMessages[safePinIndex];

  const conversationTitle = selectedChat?.groupChat
    ? chatDetails?.data?.chat?.name
    : selectedChat?.name || chatDetails?.data?.chat?.name || "Conversation";

  return chatDetails.isLoading ? (
    <Skeleton />
  ) : (
    <Fragment>
      {/* Conversation Header */}
      <Box
        sx={{
          minHeight: "5rem",
          px: { xs: 2, sm: 2.5 },
          py: 1,
          display: "flex",
          alignItems: "center",
          justifyContent: "space-between",
          gap: 1.5,
          borderBottom: "1px solid",
          borderColor: "divider",
          bgcolor: "background.paper",
          backdropFilter: "blur(10px)",
        }}
      >
        <Stack direction="row" alignItems="center" spacing={1.5} minWidth={0}>
          <AvatarCard avatar={selectedChat?.avatar || []} />
          <Stack minWidth={0}>
            <Typography variant="subtitle1" fontWeight={900} noWrap>
              {conversationTitle}
            </Typography>
            <Stack direction="row" alignItems="center" spacing={0.75}>
              <LockIcon sx={{ fontSize: 14, color: "text.secondary" }} />
              <Typography variant="caption" color="text.secondary" fontWeight={700} noWrap>
                {!isGroupChat && directChatKey
                  ? "End-to-end encrypted direct chat"
                  : "Private realtime conversation"}
              </Typography>
            </Stack>
          </Stack>
        </Stack>

        <Stack direction="row" alignItems="center" spacing={1}>
          {!isGroupChat && (
            <Tooltip title="Configure Direct-Chat E2EE Key">
              <Chip
                icon={<KeyIcon sx={{ fontSize: 16 }} />}
                label={directChatKey ? "E2EE Active" : "Set E2EE Key"}
                size="small"
                color={directChatKey ? "success" : "default"}
                variant={directChatKey ? "filled" : "outlined"}
                onClick={handleOpenKeyDialog}
                sx={{ cursor: "pointer", fontWeight: 700 }}
              />
            </Tooltip>
          )}
          <Tooltip title="Search in this chat">
            <IconButton
              size="small"
              color={searchOpen ? "primary" : "default"}
              onClick={() => setSearchOpen((prev) => !prev)}
            >
              <SearchIcon />
            </IconButton>
          </Tooltip>
        </Stack>
      </Box>

      {/* In-Chat Search Bar */}
      <Collapse in={searchOpen}>
        <Box
          sx={{
            px: 2,
            py: 1,
            borderBottom: "1px solid",
            borderColor: "divider",
            bgcolor: "background.paper",
          }}
        >
          <TextField
            fullWidth
            size="small"
            placeholder={
              !isGroupChat && directChatKey
                ? "Search decrypted & plaintext messages..."
                : "Search messages in this chat..."
            }
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            InputProps={{
              startAdornment: (
                <InputAdornment position="start">
                  <SearchIcon fontSize="small" />
                </InputAdornment>
              ),
              endAdornment: (
                <InputAdornment position="end">
                  <IconButton
                    size="small"
                    onClick={() => {
                      setSearchQuery("");
                      setSearchResults([]);
                      setSearchOpen(false);
                    }}
                  >
                    <CloseIcon fontSize="small" />
                  </IconButton>
                </InputAdornment>
              ),
            }}
          />
          {searchQuery.trim() && (
            <Paper
              variant="outlined"
              sx={{ mt: 1, maxHeight: 200, overflow: "auto" }}
            >
              {isSearching ? (
                <Typography variant="caption" sx={{ p: 1.5, display: "block" }}>
                  Searching...
                </Typography>
              ) : searchResults.length === 0 ? (
                <Typography
                  variant="caption"
                  color="text.secondary"
                  sx={{ p: 1.5, display: "block" }}
                >
                  No matching messages found.
                </Typography>
              ) : (
                <List dense disablePadding>
                  {searchResults.map((res) => {
                    const resId = res.id ?? res._id;
                    return (
                      <ListItemButton
                        key={resId}
                        onClick={() => jumpToMessage(resId)}
                      >
                        <ListItemText
                          primary={res.decryptedText || res.content}
                          secondary={res.sender?.name}
                          primaryTypographyProps={{ noWrap: true, variant: "body2" }}
                        />
                      </ListItemButton>
                    );
                  })}
                </List>
              )}
            </Paper>
          )}
        </Box>
      </Collapse>

      {/* Sticky Pinned Messages Banner */}
      {activePin && (
        <Box
          sx={{
            px: 2,
            py: 0.75,
            display: "flex",
            alignItems: "center",
            justifyContent: "space-between",
            gap: 1,
            bgcolor: "action.selected",
            borderBottom: "1px solid",
            borderColor: "divider",
          }}
        >
          <Stack
            direction="row"
            alignItems="center"
            spacing={1}
            minWidth={0}
            sx={{ cursor: "pointer", flexGrow: 1 }}
            onClick={() => jumpToMessage(activePin.messageId)}
          >
            <PushPinIcon sx={{ fontSize: 16, color: "primary.main" }} />
            <Box minWidth={0}>
              <Typography variant="caption" color="primary.main" fontWeight={800}>
                Pinned ({safePinIndex + 1}/{pinnedMessages.length}) ·{" "}
                {activePin.sender?.name}
              </Typography>
              <Typography variant="body2" noWrap>
                {resolveDisplayContent(activePin.content) || "[Attachment]"}
              </Typography>
            </Box>
          </Stack>

          <Stack direction="row" alignItems="center" spacing={0.25}>
            {pinnedMessages.length > 1 && (
              <>
                <IconButton
                  size="small"
                  onClick={() =>
                    setPinIndex(
                      (prev) =>
                        (prev - 1 + pinnedMessages.length) % pinnedMessages.length,
                    )
                  }
                >
                  <ChevronLeftIcon fontSize="small" />
                </IconButton>
                <IconButton
                  size="small"
                  onClick={() =>
                    setPinIndex((prev) => (prev + 1) % pinnedMessages.length)
                  }
                >
                  <ChevronRightIcon fontSize="small" />
                </IconButton>
              </>
            )}
            <Tooltip title="Unpin message">
              <IconButton
                size="small"
                onClick={() => handleTogglePin(activePin.messageId, true)}
              >
                <CloseIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          </Stack>
        </Box>
      )}

      {/* Message Feed */}
      <Stack
        ref={containerRef}
        boxSizing="border-box"
        padding="1rem"
        spacing="1rem"
        sx={{
          flexGrow: 1,
          minHeight: 0,
          height: activePin ? "calc(90% - 7.75rem)" : "calc(90% - 4.5rem)",
          overflowX: "hidden",
          overflowY: "auto",
          background: (theme) =>
            theme.palette.mode === "light"
              ? "radial-gradient(circle at top left, rgba(37,99,235,0.08), transparent 32rem), #eef2f7"
              : "radial-gradient(circle at top left, rgba(96,165,250,0.16), transparent 32rem), #0f172a",
        }}
      >
        {allMessages.length > 0 ? (
          allMessages.map((i, idx) => {
            const msgId = i.id ?? i._id;
            const displayMessage = isEncryptedPayload(i.content)
              ? { ...i, content: resolveDisplayContent(i.content) }
              : i;
            return (
              <MessageComponent
                key={msgId ?? idx}
                message={displayMessage}
                user={user}
                isPinned={Boolean(msgId && pinnedIdSet.has(String(msgId)))}
                isHighlighted={Boolean(
                  msgId && String(msgId) === String(highlightedMessageId),
                )}
                onTogglePin={handleTogglePin}
                registerRef={(el) => {
                  if (msgId && el) {
                    messageRefs.current[String(msgId)] = el;
                  }
                }}
              />
            );
          })
        ) : (
          <Stack
            alignItems="center"
            justifyContent="center"
            spacing={1.5}
            sx={{
              minHeight: "100%",
              textAlign: "center",
              color: "text.secondary",
            }}
          >
            <Box
              sx={{
                width: 76,
                height: 76,
                borderRadius: "50%",
                display: "grid",
                placeItems: "center",
                bgcolor: "action.selected",
                color: "primary.main",
              }}
            >
              <ChatBubbleOutlineIcon sx={{ fontSize: 38 }} />
            </Box>
            <Typography variant="h6" color="text.primary" fontWeight={900}>
              Start the conversation
            </Typography>
            <Typography maxWidth={320}>
              Send a message to {conversationTitle} and it will appear here instantly.
            </Typography>
          </Stack>
        )}

        {userTyping && <TypingLoader />}

        <div ref={bottomRef} />
      </Stack>

      {/* Message Composer */}
      <form
        style={{
          height: "10%",
        }}
        onSubmit={submitHandler}
      >
        <Stack
          direction="row"
          height="100%"
          padding="0.85rem 1rem"
          alignItems="center"
          position="relative"
          sx={{
            bgcolor: "background.paper",
            borderTop: "1px solid",
            borderColor: "divider",
          }}
        >
          <IconButton
            sx={{
              position: "absolute",
              left: "1rem",
              rotate: "30deg",
            }}
            onClick={attatchFileMEnuHanlder}
          >
            <AttachFileIcon />
          </IconButton>
          <InputBox
            placeholder="Type a message..."
            value={message}
            onChange={messageOnChangeHandler}
          />
          <IconButton
            type="submit"
            sx={{
              bgcolor: "primary.main",
              color: "white",
              marginLeft: "1rem",
              width: 44,
              height: 44,
              "&:hover": {
                bgcolor: "primary.dark",
              },
            }}
          >
            <SendIcon />
          </IconButton>
        </Stack>
      </form>

      <FileMenu anchorEl={fileMenuAnchor} chatId={chatId} />

      {/* Direct-Chat E2EE Key Dialog */}
      <Dialog
        open={keyDialogOpen}
        onClose={() => setKeyDialogOpen(false)}
        fullWidth
        maxWidth="xs"
      >
        <DialogTitle>Direct-Chat Encryption Key</DialogTitle>
        <DialogContent>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            Share a secret key out-of-band with your friend. Messages are encrypted
            in your browser (AES-256-GCM) and never readable by the server. Leave
            empty to disable encryption.
          </Typography>
          <TextField
            autoFocus
            fullWidth
            size="small"
            type="password"
            label="Shared Secret Key"
            value={keyInput}
            onChange={(e) => setKeyInput(e.target.value)}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setKeyDialogOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleSaveKey}>
            Save Key
          </Button>
        </DialogActions>
      </Dialog>
    </Fragment>
  );
};

const EnhancedChat = Applayout()(Chat);
export default EnhancedChat;
