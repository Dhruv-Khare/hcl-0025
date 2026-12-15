package com.patrachar.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AddMembersRequest {

    @NotNull(message = "Chat ID is required")
    private Long chatId;

    @NotEmpty(message = "Members list cannot be empty")
    private List<Long> members;
}
