package com.patrachar.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminVerifyRequest {

    @NotBlank(message = "Secret key is required")
    private String secretKey;
}
