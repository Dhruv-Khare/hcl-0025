package com.patrachar.dto.response;

import java.util.List;

public record MessageContextResponse(
        boolean success,
        int page,
        List<MessageDto> messages,
        Long targetMessageId
) {
}
