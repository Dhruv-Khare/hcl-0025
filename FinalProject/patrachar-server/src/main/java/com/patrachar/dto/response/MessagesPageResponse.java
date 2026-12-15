package com.patrachar.dto.response;

import java.util.List;

public record MessagesPageResponse(boolean success, List<MessageDto> messages, int totalPages) {
}
