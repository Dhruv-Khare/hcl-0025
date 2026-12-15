package com.patrachar.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class NewGroupRequest {

    @NotBlank(message = "Group name is required")
    @Size(max = 120, message = "Group name cannot exceed 120 characters")
    private String name;

    @NotEmpty(message = "Members list cannot be empty")
    private List<Long> members;
}
