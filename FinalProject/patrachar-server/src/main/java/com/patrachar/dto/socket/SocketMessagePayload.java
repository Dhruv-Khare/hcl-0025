package com.patrachar.dto.socket;

import com.patrachar.dto.response.MessageDto;

public record SocketMessagePayload(Long chatId, MessageDto message) {
}
