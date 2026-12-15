package com.patrachar.service;

import com.patrachar.constant.AppConstants;
import com.patrachar.constant.SocketEvents;
import com.patrachar.dto.request.SendAttachmentRequest;
import com.patrachar.dto.response.AttachmentDto;
import com.patrachar.dto.response.GlobalSearchResponse;
import com.patrachar.dto.response.MessageContextResponse;
import com.patrachar.dto.response.MessageDto;
import com.patrachar.dto.response.MessageSearchResponse;
import com.patrachar.dto.response.MessageSearchResultDto;
import com.patrachar.dto.response.MessageSenderDto;
import com.patrachar.dto.response.MessagesPageResponse;
import com.patrachar.dto.response.SendAttachmentResponse;
import com.patrachar.dto.socket.ChatAlertPayload;
import com.patrachar.dto.socket.SocketMessagePayload;
import com.patrachar.entity.Chat;
import com.patrachar.entity.Message;
import com.patrachar.entity.MessageAttachment;
import com.patrachar.entity.User;
import com.patrachar.exception.BadRequestException;
import com.patrachar.exception.ForbiddenException;
import com.patrachar.exception.ResourceNotFoundException;
import com.patrachar.repository.ChatRepository;
import com.patrachar.repository.MessageRepository;
import com.patrachar.repository.UserRepository;
import com.patrachar.websocket.SocketEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {

    private static final int MAX_PAGE_LIMIT = 50;

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;
    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;
    private final SocketEventPublisher socketEventPublisher;

    @Transactional
    public SendAttachmentResponse sendAttachments(Long senderId, SendAttachmentRequest request) {
        Chat chat = chatRepository.findWithMembersById(request.getChatId())
                .orElseThrow(() -> new ResourceNotFoundException("Chat not found"));

        boolean isMember = chat.getMembers().stream().anyMatch(m -> m.getId().equals(senderId));
        if (!isMember) {
            throw new ForbiddenException("You are not allowed to send attachments in this chat");
        }

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<CloudinaryService.UploadResult> uploaded = cloudinaryService.uploadFiles(request.getFiles());

        try {
            Message message = Message.builder()
                    .content("")
                    .sender(sender)
                    .chat(chat)
                    .build();

            List<MessageAttachment> attachments = uploaded.stream()
                    .map(result -> MessageAttachment.builder()
                            .message(message)
                            .publicId(result.publicId())
                            .url(result.url())
                            .build())
                    .toList();
            message.getAttachments().addAll(attachments);

            Message savedMessage = messageRepository.save(message);
            chat.setUpdatedAt(Instant.now());
            chatRepository.save(chat);

            MessageDto dto = broadcastNewMessage(chat, senderId, savedMessage);
            return new SendAttachmentResponse(true, dto);
        } catch (RuntimeException ex) {
            cloudinaryService.deleteFiles(
                    uploaded.stream().map(CloudinaryService.UploadResult::publicId).toList()
            );
            throw ex;
        }
    }

    @Transactional
    public MessageDto saveAndBroadcastTextMessage(Long senderId, Long chatId, String content) {
        if (chatId == null) {
            throw new BadRequestException("Chat ID is required");
        }
        if (content == null || content.isBlank()) {
            throw new BadRequestException("Message content cannot be empty");
        }

        Chat chat = chatRepository.findWithMembersById(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat not found"));

        boolean isMember = chat.getMembers().stream().anyMatch(m -> m.getId().equals(senderId));
        if (!isMember) {
            throw new ForbiddenException("You are not allowed to send messages in this chat");
        }

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Message savedMessage = messageRepository.save(Message.builder()
                .content(content)
                .sender(sender)
                .chat(chat)
                .build());

        chat.setUpdatedAt(Instant.now());
        chatRepository.save(chat);

        return broadcastNewMessage(chat, senderId, savedMessage);
    }

    private MessageDto broadcastNewMessage(Chat chat, Long senderId, Message savedMessage) {
        MessageDto dto = toMessageDto(savedMessage);
        List<Long> allMemberIds = chat.getMembers().stream().map(User::getId).toList();
        List<Long> recipientIds = allMemberIds.stream()
                .filter(id -> !id.equals(senderId))
                .toList();

        socketEventPublisher.sendToUsers(
                allMemberIds,
                SocketEvents.QUEUE_MESSAGES,
                new SocketMessagePayload(chat.getId(), dto)
        );
        socketEventPublisher.sendToUsers(
                recipientIds,
                SocketEvents.QUEUE_ALERTS,
                new ChatAlertPayload(chat.getId())
        );
        return dto;
    }

    @Transactional(readOnly = true)
    public MessagesPageResponse getChatMessages(Long currentUserId, Long chatId, int page, int limit) {
        if (!chatRepository.existsByIdAndMembersId(chatId, currentUserId)) {
            throw new ForbiddenException("You are not allowed to access this chat's messages");
        }

        int safePage = normalizePage(page);
        int safeLimit = normalizeLimit(limit);

        Page<Message> result = messageRepository.findByChatId(
                chatId,
                PageRequest.of(safePage - 1, safeLimit, Sort.by(Sort.Direction.DESC, "createdAt"))
        );

        List<MessageDto> chronological = new ArrayList<>(
                result.getContent().stream().map(this::toMessageDto).toList()
        );
        Collections.reverse(chronological);

        return new MessagesPageResponse(true, chronological, result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public MessageSearchResponse searchInChat(Long currentUserId, Long chatId, String query, int page, int limit) {
        if (!chatRepository.existsByIdAndMembersId(chatId, currentUserId)) {
            throw new ForbiddenException("You are not allowed to search messages in this chat");
        }

        String keyword = validateSearchQuery(query);
        int safePage = normalizePage(page);
        int safeLimit = normalizeLimit(limit);
        PageRequest pageable = PageRequest.of(safePage - 1, safeLimit);

        Optional<String> booleanQuery = buildBooleanQuery(keyword);
        Page<Message> result = booleanQuery
                .map(bq -> messageRepository.searchInChatFullText(chatId, bq, pageable))
                .filter(Page::hasContent)
                .orElseGet(() -> messageRepository.searchInChatLike(chatId, keyword, pageable));

        List<MessageDto> messages = result.getContent().stream()
                .map(this::toMessageDto)
                .toList();

        return new MessageSearchResponse(true, messages, result.getTotalPages(), result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public GlobalSearchResponse searchGlobal(Long currentUserId, String query, int page, int limit) {
        String keyword = validateSearchQuery(query);
        int safePage = normalizePage(page);
        int safeLimit = normalizeLimit(limit);
        PageRequest pageable = PageRequest.of(safePage - 1, safeLimit);

        Optional<String> booleanQuery = buildBooleanQuery(keyword);
        Page<Message> result = booleanQuery
                .map(bq -> messageRepository.searchGlobalFullText(currentUserId, bq, pageable))
                .filter(Page::hasContent)
                .orElseGet(() -> messageRepository.searchGlobalLike(currentUserId, keyword, pageable));

        List<MessageSearchResultDto> messages = result.getContent().stream()
                .map(message -> toSearchResultDto(message, currentUserId))
                .toList();

        return new GlobalSearchResponse(true, messages, result.getTotalPages(), result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public MessageContextResponse getMessageContext(Long currentUserId, Long chatId, Long messageId, int limit) {
        if (!chatRepository.existsByIdAndMembersId(chatId, currentUserId)) {
            throw new ForbiddenException("You are not allowed to access this chat's messages");
        }

        Message target = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        if (!target.getChat().getId().equals(chatId)) {
            throw new BadRequestException("Message does not belong to this chat");
        }

        int safeLimit = normalizeLimit(limit);
        long newerCount = messageRepository.countByChatIdAndCreatedAtGreaterThan(chatId, target.getCreatedAt());
        int targetPage = (int) (newerCount / safeLimit) + 1;

        Page<Message> pageResult = messageRepository.findByChatId(
                chatId,
                PageRequest.of(targetPage - 1, safeLimit, Sort.by(Sort.Direction.DESC, "createdAt"))
        );

        List<MessageDto> chronological = new ArrayList<>(
                pageResult.getContent().stream().map(this::toMessageDto).toList()
        );
        Collections.reverse(chronological);

        return new MessageContextResponse(true, targetPage, chronological, messageId);
    }

    private String validateSearchQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            throw new BadRequestException("Search query cannot be empty");
        }
        return query.trim();
    }

    private int normalizePage(int page) {
        return Math.max(1, page);
    }

    private int normalizeLimit(int limit) {
        return Math.min(MAX_PAGE_LIMIT, Math.max(1, limit <= 0 ? AppConstants.DEFAULT_PAGE_LIMIT : limit));
    }

    private Optional<String> buildBooleanQuery(String trimmedQuery) {
        if (trimmedQuery.length() < 3) {
            return Optional.empty();
        }
        List<String> tokens = Arrays.stream(trimmedQuery.split("\\s+"))
                .map(token -> token.replaceAll("[^\\p{L}\\p{N}]", ""))
                .filter(token -> token.length() >= 3)
                .toList();

        if (tokens.isEmpty()) {
            return Optional.empty();
        }

        String booleanQuery = tokens.stream()
                .map(token -> "+" + token + "*")
                .collect(Collectors.joining(" "));
        return Optional.of(booleanQuery);
    }

    private MessageSearchResultDto toSearchResultDto(Message message, Long viewerId) {
        Chat chat = message.getChat();
        String chatName = chat.isGroupChat()
                ? chat.getName()
                : chat.getMembers().stream()
                .filter(member -> !member.getId().equals(viewerId))
                .map(User::getName)
                .findFirst()
                .orElse(chat.getName());

        return new MessageSearchResultDto(
                message.getId(),
                chat.getId(),
                chatName,
                chat.isGroupChat(),
                message.getContent(),
                new MessageSenderDto(message.getSender().getId(), message.getSender().getName()),
                message.getCreatedAt()
        );
    }

    public MessageDto toMessageDto(Message message) {
        List<AttachmentDto> attachments = message.getAttachments() == null
                ? List.of()
                : message.getAttachments().stream()
                .map(att -> new AttachmentDto(att.getPublicId(), att.getUrl()))
                .toList();

        MessageSenderDto senderDto = new MessageSenderDto(
                message.getSender().getId(),
                message.getSender().getName()
        );

        return new MessageDto(
                message.getId(),
                message.getContent(),
                attachments,
                senderDto,
                message.getChat().getId(),
                message.getCreatedAt()
        );
    }
}
