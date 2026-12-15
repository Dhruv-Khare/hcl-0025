package com.patrachar.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI patracharOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Patrachar API")
                        .description("Real-Time Chat & Collaboration Platform REST API")
                        .version("v1"));
    }

    @Bean
    public OpenApiCustomizer globalErrorResponsesCustomizer() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            Content errorContent = new Content().addMediaType(
                    org.springframework.http.MediaType.APPLICATION_JSON_VALUE,
                    new MediaType().schema(new Schema<>().$ref("#/components/schemas/ApiResponse"))
            );

            openApi.getPaths().values().forEach(pathItem ->
                    pathItem.readOperations().forEach(operation -> {
                        ApiResponses responses = operation.getResponses();
                        responses.putIfAbsent("400", new ApiResponse().description("Bad Request / Validation Error").content(errorContent));
                        responses.putIfAbsent("401", new ApiResponse().description("Unauthorized").content(errorContent));
                        responses.putIfAbsent("403", new ApiResponse().description("Forbidden").content(errorContent));
                        responses.putIfAbsent("404", new ApiResponse().description("Resource Not Found").content(errorContent));
                    })
            );
        };
    }
}
