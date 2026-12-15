package com.patrachar.dto.socket;

public record TypingEventPayload(Long chatId, boolean typing, Long userId) {
}
