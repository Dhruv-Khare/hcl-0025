package com.patrachar.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class RegisterRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Username is required")
    @Pattern(
            regexp = "^[a-zA-Z0-9_.-]{3,50}$",
            message = "Username must be 3-50 characters and contain only letters, numbers, _, ., or -"
    )
    private String userName;

    @NotBlank(message = "Bio is required")
    @Size(max = 255, message = "Bio cannot exceed 255 characters")
    private String bio;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
    private String password;

    @NotNull(message = "Please upload a profile avatar")
    @Schema(description = "Profile avatar image", type = "string", format = "binary")
    private MultipartFile avatar;
}
