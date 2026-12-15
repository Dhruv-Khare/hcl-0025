package com.patrachar.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SendFriendRequestDto {

    @NotNull(message = "Target userId is required")
    private Long userId;
}
