package com.patrachar.dto.response;

import java.time.Instant;

public record UserDto(
        Long id,
        String name,
        String userName,
        String bio,
        AvatarDto avatar,
        Instant createdAt
) {
}
