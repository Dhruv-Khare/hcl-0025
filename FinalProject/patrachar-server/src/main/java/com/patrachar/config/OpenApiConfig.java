package com.patrachar.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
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
}
