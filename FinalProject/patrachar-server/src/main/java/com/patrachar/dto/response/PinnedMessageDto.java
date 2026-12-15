package com.patrachar.dto.response;

import java.time.Instant;

public record PinnedMessageDto(
        Long id,
        Long messageId,
        Long chatId,
        String content,
        MessageSenderDto sender,
        MessageSenderDto pinnedBy,
        Instant pinnedAt
) {
}
