package com.patrachar.dto.response;

import java.time.Instant;
import java.util.List;

public record MessageDto(
        Long id,
        String content,
        List<AttachmentDto> attachments,
        MessageSenderDto sender,
        Long chatId,
        Instant createdAt
) {
}
