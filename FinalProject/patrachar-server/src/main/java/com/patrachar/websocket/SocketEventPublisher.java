package com.patrachar.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Slf4j
@Component
@RequiredArgsConstructor
public class SocketEventPublisher {

    private final ObjectProvider<SimpMessagingTemplate> messagingTemplateProvider;

    public void sendToUser(Long userId, String destination, Object payload) {
        SimpMessagingTemplate template = messagingTemplateProvider.getIfAvailable();
        if (template == null) {
            log.debug("WebSocket broker not active yet; skipping event to user {} at {}", userId, destination);
            return;
        }
        template.convertAndSendToUser(String.valueOf(userId), destination, payload);
    }

    public void sendToUsers(Collection<Long> userIds, String destination, Object payload) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        userIds.forEach(userId -> sendToUser(userId, destination, payload));
    }

    public void broadcast(String destination, Object payload) {
        SimpMessagingTemplate template = messagingTemplateProvider.getIfAvailable();
        if (template == null) {
            log.debug("WebSocket broker not active yet; skipping broadcast to {}", destination);
            return;
        }
        template.convertAndSend(destination, payload);
    }
}
