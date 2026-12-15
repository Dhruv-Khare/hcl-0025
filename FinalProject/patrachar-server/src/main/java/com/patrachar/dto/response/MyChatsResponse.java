package com.patrachar.dto.response;

import java.util.List;

public record MyChatsResponse(boolean success, List<ChatSummaryDto> chats) {
}
