package com.patrachar.websocket;

import com.patrachar.constant.SocketEvents;
import com.patrachar.dto.socket.ChatPresenceRequest;
import com.patrachar.dto.socket.SendMessageSocketRequest;
import com.patrachar.dto.socket.TypingEventPayload;
import com.patrachar.dto.socket.TypingSocketRequest;
import com.patrachar.exception.UnauthorizedException;
import com.patrachar.security.UserPrincipal;
import com.patrachar.service.ChatService;
import com.patrachar.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final MessageService messageService;
    private final ChatService chatService;
    private final OnlineUserRegistry onlineUserRegistry;
    private final SocketEventPublisher socketEventPublisher;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload SendMessageSocketRequest request, Principal principal) {
        Long senderId = resolveUserId(principal);
        if (request == null) {
            return;
        }
        messageService.saveAndBroadcastTextMessage(senderId, request.chatId(), request.message());
    }

    @MessageMapping("/chat.typing.start")
    public void startTyping(@Payload TypingSocketRequest request, Principal principal) {
        Long userId = resolveUserId(principal);
        if (request == null || request.chatId() == null) {
            return;
        }
        List<Long> otherMembers = chatService.getAuthorizedOtherMemberIds(request.chatId(), userId);
        socketEventPublisher.sendToUsers(
                otherMembers,
                SocketEvents.QUEUE_TYPING,
                new TypingEventPayload(request.chatId(), true, userId)
        );
    }

    @MessageMapping("/chat.typing.stop")
    public void stopTyping(@Payload TypingSocketRequest request, Principal principal) {
        Long userId = resolveUserId(principal);
        if (request == null || request.chatId() == null) {
            return;
        }
        List<Long> otherMembers = chatService.getAuthorizedOtherMemberIds(request.chatId(), userId);
        socketEventPublisher.sendToUsers(
                otherMembers,
                SocketEvents.QUEUE_TYPING,
                new TypingEventPayload(request.chatId(), false, userId)
        );
    }

    @MessageMapping("/chat.join")
    public void joinChat(@Payload ChatPresenceRequest request, Principal principal) {
        Long userId = resolveUserId(principal);
        if (request == null || request.chatId() == null) {
            return;
        }
        List<Long> memberIds = chatService.getAuthorizedMemberIds(request.chatId(), userId);
        socketEventPublisher.sendToUsers(
                memberIds,
                SocketEvents.QUEUE_ONLINE,
                onlineUserRegistry.getOnlineUserIds()
        );
    }

    @MessageMapping("/chat.leave")
    public void leaveChat(@Payload ChatPresenceRequest request, Principal principal) {
        Long userId = resolveUserId(principal);
        if (request == null || request.chatId() == null) {
            return;
        }
        List<Long> memberIds = chatService.getAuthorizedMemberIds(request.chatId(), userId);
        socketEventPublisher.sendToUsers(
                memberIds,
                SocketEvents.QUEUE_ONLINE,
                onlineUserRegistry.getOnlineUserIds()
        );
    }

    @MessageExceptionHandler
    public void handleSocketException(Exception ex) {
        log.warn("WebSocket message handling error: {}", ex.getMessage());
    }

    private Long resolveUserId(Principal principal) {
        if (principal instanceof UserPrincipal userPrincipal) {
            return userPrincipal.id();
        }
        if (principal != null && principal.getName() != null) {
            try {
                return Long.parseLong(principal.getName());
            } catch (NumberFormatException ignored) {
                // Fall through to UnauthorizedException
            }
        }
        throw new UnauthorizedException("Unauthenticated WebSocket session");
    }
}
