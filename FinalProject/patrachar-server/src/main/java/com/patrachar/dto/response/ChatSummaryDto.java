package com.patrachar.dto.response;

import java.util.List;

public record ChatSummaryDto(
        Long id,
        boolean groupChat,
        String name,
        List<String> avatar,
        List<Long> members
) {
}
