package com.patrachar.dto.response;

public record AdminUserDto(
        Long id,
        String name,
        String userName,
        String avatar,
        long groups,
        long friends
) {
}
