package com.patrachar.dto.response;

import java.util.List;

public record AdminStatsDto(
        long totalUsers,
        long totalChats,
        long totalGroups,
        long totalMessages,
        List<Long> messagesLast7Days
) {
}
