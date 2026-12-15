package com.patrachar.dto.socket;

public record SendMessageSocketRequest(Long chatId, String message) {
}
