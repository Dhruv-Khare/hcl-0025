package com.patrachar.dto.response;

import java.util.List;

public record NotificationsResponse(boolean success, List<FriendNotificationDto> allRequest) {
}
