package com.patrachar.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RenameGroupRequest {
    
    @NotBlank(message = "Name is required")
    @Size(max=120, message = "Name cannot exceed 120 characters")
    private String name;
    
}
