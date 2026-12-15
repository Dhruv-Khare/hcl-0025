package com.patrachar.dto.response;

import java.util.List;

public record GlobalSearchResponse(
        boolean success,
        List<MessageSearchResultDto> messages,
        int totalPages,
        long totalResults
) {
}
