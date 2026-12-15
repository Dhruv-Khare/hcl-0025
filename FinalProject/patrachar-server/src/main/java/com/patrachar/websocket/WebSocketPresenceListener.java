package com.patrachar.websocket;

import com.patrachar.constant.SocketEvents;
import com.patrachar.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.security.Principal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class WebSocketPresenceListener {

    private final OnlineUserRegistry onlineUserRegistry;
    private final SocketEventPublisher socketEventPublisher;

    @EventListener
    public void handleSessionConnected(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Principal user = accessor.getUser();
        String sessionId = accessor.getSessionId();

        if (user instanceof UserPrincipal principal && sessionId != null) {
            onlineUserRegistry.registerSession(principal.id(), sessionId);
            socketEventPublisher.broadcast(SocketEvents.TOPIC_ONLINE_USERS, onlineUserRegistry.getOnlineUserIds());
        }
    }

    @EventListener
    public void handleSessionSubscribe(SessionSubscribeEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = accessor.getDestination();
        Principal user = accessor.getUser();

        if (user instanceof UserPrincipal principal && destination != null
                && (destination.equals(SocketEvents.TOPIC_ONLINE_USERS) || destination.endsWith(SocketEvents.QUEUE_ONLINE))) {
            List<String> onlineUsers = onlineUserRegistry.getOnlineUserIds();
            socketEventPublisher.sendToUser(principal.id(), SocketEvents.QUEUE_ONLINE, onlineUsers);
        }
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();
        onlineUserRegistry.removeSession(sessionId)
                .ifPresent(ignored -> socketEventPublisher.broadcast(
                        SocketEvents.TOPIC_ONLINE_USERS,
                        onlineUserRegistry.getOnlineUserIds()
                ));
    }
}
