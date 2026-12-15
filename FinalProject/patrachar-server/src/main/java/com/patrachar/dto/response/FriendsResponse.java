package com.patrachar.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record FriendsResponse(
        boolean success,
        List<UserSummaryDto> friends,
        List<UserSummaryDto> availableFriends
) {
}
