package com.patrachar.dto.response;

import java.util.List;

public record UserSearchResponse(boolean success, List<UserSummaryDto> users) {
}
