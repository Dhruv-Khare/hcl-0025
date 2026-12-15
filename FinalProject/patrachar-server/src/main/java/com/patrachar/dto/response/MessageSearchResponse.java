package com.patrachar.dto.response;

import java.util.List;

public record MessageSearchResponse(
        boolean success,
        List<MessageDto> messages,
        int totalPages,
        long totalResults
) {
}
