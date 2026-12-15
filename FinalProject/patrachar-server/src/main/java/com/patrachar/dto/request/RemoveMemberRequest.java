package com.patrachar.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RemoveMemberRequest {

    @NotNull(message = "Chat ID is required")
    private Long chatId;

    @NotNull(message = "User ID is required")
    private Long userId;
}
