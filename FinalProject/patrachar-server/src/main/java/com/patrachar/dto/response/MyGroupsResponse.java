package com.patrachar.dto.response;

import java.util.List;

public record MyGroupsResponse(boolean success, List<ChatSummaryDto> groups) {
}
