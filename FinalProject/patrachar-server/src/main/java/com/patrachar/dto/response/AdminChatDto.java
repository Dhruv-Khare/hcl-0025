package com.patrachar.dto.response;

import java.util.List;

public record AdminChatDto(
        Long id,
        String name,
        boolean groupChat,
        List<String> avatar,
        List<UserSummaryDto> members,
        UserSummaryDto creator,
        int totalMembers,
        long totalMessages
) {
}
