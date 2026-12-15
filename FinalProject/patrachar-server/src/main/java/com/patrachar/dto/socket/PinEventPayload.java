package com.patrachar.dto.socket;

import com.patrachar.dto.response.PinnedMessageDto;

public record PinEventPayload(Long chatId, PinnedMessageDto pinnedMessage) {
}
