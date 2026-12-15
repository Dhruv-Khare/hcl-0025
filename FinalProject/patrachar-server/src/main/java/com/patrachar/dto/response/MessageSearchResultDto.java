package com.patrachar.dto.response;

import java.time.Instant;

public record MessageSearchResultDto(
        Long id,
        Long chatId,
        String chatName,
        boolean groupChat,
        String content,
        MessageSenderDto sender,
        Instant createdAt
) {
}
