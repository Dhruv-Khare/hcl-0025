package com.patrachar.service;

import com.patrachar.constant.AppConstants;
import com.patrachar.constant.SocketEvents;
import com.patrachar.dto.response.ApiResponse;
import com.patrachar.dto.response.MessageSenderDto;
import com.patrachar.dto.response.PinResponse;
import com.patrachar.dto.response.PinnedMessageDto;
import com.patrachar.dto.response.PinnedMessagesResponse;
import com.patrachar.dto.socket.AlertPayload;
import com.patrachar.dto.socket.PinEventPayload;
import com.patrachar.dto.socket.UnpinEventPayload;
import com.patrachar.entity.Chat;
import com.patrachar.entity.Message;
import com.patrachar.entity.PinnedMessage;
import com.patrachar.entity.User;
import com.patrachar.exception.BadRequestException;
import com.patrachar.exception.ForbiddenException;
import com.patrachar.exception.ResourceNotFoundException;
import com.patrachar.repository.ChatRepository;
import com.patrachar.repository.MessageRepository;
import com.patrachar.repository.PinnedMessageRepository;
import com.patrachar.repository.UserRepository;
import com.patrachar.websocket.SocketEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PinMessageService {

    private final PinnedMessageRepository pinnedMessageRepository;
    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final SocketEventPublisher socketEventPublisher;

    @Transactional
    public PinResponse pinMessage(Long currentUserId, Long chatId, Long messageId) {
        Chat chat = loadAuthorizedChat(chatId, currentUserId);

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        if (!message.getChat().getId().equals(chatId)) {
            throw new BadRequestException("Message does not belong to this chat");
        }

        if (pinnedMessageRepository.existsByChatIdAndMessageId(chatId, messageId)) {
            throw new BadRequestException("Message is already pinned");
        }

        if (pinnedMessageRepository.countByChatId(chatId) >= AppConstants.MAX_PINNED_MESSAGES) {
            throw new BadRequestException("Maximum " + AppConstants.MAX_PINNED_MESSAGES + " pinned messages allowed per chat");
        }

        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        PinnedMessage savedPin = pinnedMessageRepository.save(PinnedMessage.builder()
                .chat(chat)
                .message(message)
                .pinnedBy(currentUser)
                .build());

        PinnedMessageDto dto = toPinnedMessageDto(savedPin);
        List<Long> memberIds = chat.getMembers().stream().map(User::getId).toList();

        socketEventPublisher.sendToUsers(
                memberIds,
                SocketEvents.QUEUE_PINS,
                new PinEventPayload(chatId, dto)
        );
        socketEventPublisher.sendToUsers(
                memberIds,
                SocketEvents.QUEUE_SYSTEM_ALERT,
                new AlertPayload(chatId, currentUser.getName() + " pinned a message")
        );

        return new PinResponse(true, dto);
    }

    @Transactional
    public ApiResponse unpinMessage(Long currentUserId, Long chatId, Long messageId) {
        Chat chat = loadAuthorizedChat(chatId, currentUserId);

        PinnedMessage pinned = pinnedMessageRepository.findByChatIdAndMessageId(chatId, messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Pinned message not found"));

        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        pinnedMessageRepository.delete(pinned);

        List<Long> memberIds = chat.getMembers().stream().map(User::getId).toList();
        socketEventPublisher.sendToUsers(
                memberIds,
                SocketEvents.QUEUE_PINS,
                new UnpinEventPayload(chatId, messageId)
        );
        socketEventPublisher.sendToUsers(
                memberIds,
                SocketEvents.QUEUE_SYSTEM_ALERT,
                new AlertPayload(chatId, currentUser.getName() + " unpinned a message")
        );

        return ApiResponse.ok("Message unpinned");
    }

    @Transactional(readOnly = true)
    public PinnedMessagesResponse getPinnedMessages(Long currentUserId, Long chatId) {
        if (!chatRepository.existsByIdAndMembersId(chatId, currentUserId)) {
            throw new ForbiddenException("You are not allowed to access this chat's pinned messages");
        }

        List<PinnedMessageDto> pinnedMessages = pinnedMessageRepository
                .findByChatIdOrderByPinnedAtDesc(chatId)
                .stream()
                .map(this::toPinnedMessageDto)
                .toList();

        return new PinnedMessagesResponse(true, pinnedMessages);
    }

    private Chat loadAuthorizedChat(Long chatId, Long userId) {
        Chat chat = chatRepository.findWithMembersById(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat not found"));

        boolean isMember = chat.getMembers().stream().anyMatch(m -> m.getId().equals(userId));
        if (!isMember) {
            throw new ForbiddenException("You are not allowed to access this chat");
        }
        return chat;
    }

    private PinnedMessageDto toPinnedMessageDto(PinnedMessage pinned) {
        Message message = pinned.getMessage();
        String content = message.getContent() != null ? message.getContent() : "";

        return new PinnedMessageDto(
                pinned.getId(),
                message.getId(),
                pinned.getChat().getId(),
                content,
                new MessageSenderDto(message.getSender().getId(), message.getSender().getName()),
                new MessageSenderDto(pinned.getPinnedBy().getId(), pinned.getPinnedBy().getName()),
                pinned.getPinnedAt()
        );
    }
}
