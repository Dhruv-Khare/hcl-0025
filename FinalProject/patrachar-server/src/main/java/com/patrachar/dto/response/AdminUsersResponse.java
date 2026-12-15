package com.patrachar.dto.response;

import java.util.List;

public record AdminUsersResponse(boolean success, List<AdminUserDto> users) {
}
