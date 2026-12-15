package com.patrachar.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse {

    private boolean success;

    private String message;

    // Factory method for successful responses
    public static ApiResponse ok(String message) {
        return new ApiResponse(true, message);
    }

    // Factory method for error responses
    public static ApiResponse error(String message) {
        return new ApiResponse(false, message);
    }
}