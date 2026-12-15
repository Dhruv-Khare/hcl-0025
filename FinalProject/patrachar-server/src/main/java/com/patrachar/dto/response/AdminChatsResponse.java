package com.patrachar.dto.response;

import java.util.List;

public record AdminChatsResponse(boolean success, List<AdminChatDto> chats) {
}
