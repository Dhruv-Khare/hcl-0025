package com.patrachar.dto.response;

import java.util.List;

public record ChatDetailsDto(
        Long id,
        String name,
        boolean groupChat,
        Long creatorId,
        List<?> members
) {
}
