package com.patrachar.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AcceptFriendRequestDto {

    @NotNull(message = "Request ID is required")
    private Long requestId;

    @NotNull(message = "Accept flag is required")
    private Boolean accept;
}
