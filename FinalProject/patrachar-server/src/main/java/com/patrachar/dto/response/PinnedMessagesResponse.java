package com.patrachar.dto.response;

import java.util.List;

public record PinnedMessagesResponse(boolean success, List<PinnedMessageDto> pinnedMessages) {
}
