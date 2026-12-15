package com.patrachar.dto.response;

import java.time.Instant;
import java.util.List;

public record AdminMessageDto(
        Long id,
        String content,
        List<AttachmentDto> attachments,
        UserSummaryDto sender,
        Long chat,
        boolean groupChat,
        Instant createdAt
) {
}
