package com.patrachar.dto.response;

import java.util.List;

public record AdminMessagesResponse(boolean success, List<AdminMessageDto> messages) {
}
