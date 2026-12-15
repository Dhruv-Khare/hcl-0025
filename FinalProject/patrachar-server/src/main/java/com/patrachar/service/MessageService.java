package com.patrachar.service;

import com.patrachar.constant.AppConstants;
import com.patrachar.constant.SocketEvents;
import com.patrachar.dto.request.SendAttachmentRequest;
import com.patrachar.dto.response.AttachmentDto;
import com.patrachar.dto.response.MessageDto;
import com.patrachar.dto.response.MessageSenderDto;
import com.patrachar.dto.response.MessagesPageResponse;
import com.patrachar.dto.response.SendAttachmentResponse;
import com.patrachar.dto.socket.ChatAlertPayload;
import com.patrachar.dto.socket.SocketMessagePayload;
import com.patrachar.entity.Chat;
import com.patrachar.entity.Message;
import com.patrachar.entity.MessageAttachment;
import com.patrachar.entity.User;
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
import java.util.Collections;
import java.util.List;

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

            return new SendAttachmentResponse(true, dto);
        } catch (RuntimeException ex) {
            cloudinaryService.deleteFiles(
                    uploaded.stream().map(CloudinaryService.UploadResult::publicId).toList()
            );
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public MessagesPageResponse getChatMessages(Long currentUserId, Long chatId, int page, int limit) {
        if (!chatRepository.existsByIdAndMembersId(chatId, currentUserId)) {
            throw new ForbiddenException("You are not allowed to access this chat's messages");
        }

        int safePage = Math.max(1, page);
        int safeLimit = Math.min(MAX_PAGE_LIMIT, Math.max(1, limit <= 0 ? AppConstants.DEFAULT_PAGE_LIMIT : limit));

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
