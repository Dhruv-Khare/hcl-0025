package com.patrachar.dto.request;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class SendAttachmentRequest {

    @NotNull(message = "Chat ID is required")
    private Long chatId;

    @NotEmpty(message = "Files list cannot be empty")
    @Size(max = 5, message = "Cannot send more than 5 files at once")
    @ArraySchema(schema = @Schema(type = "string", format = "binary"))
    private List<MultipartFile> files;
}
