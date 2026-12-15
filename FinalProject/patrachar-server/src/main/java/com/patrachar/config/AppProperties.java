package com.patrachar.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    // Application environment mode
    private String envMode;

    // JWT Configuration
    private Jwt jwt = new Jwt();

    // Admin Configuration
    private Admin admin = new Admin();

    // CORS Configuration
    private Cors cors = new Cors();

    // Cloudinary Configuration
    private Cloudinary cloudinary = new Cloudinary();


    // Check whether application is running in production
    public boolean isProduction() {
        return "PRODUCTION".equalsIgnoreCase(envMode);
    }


    // ==================== JWT Configuration ====================

    @Getter
    @Setter
    public static class Jwt {

        private String secret;

        private long userExpirationMs;

        private long adminExpirationMs;
    }


    // ==================== Admin Configuration ====================

    @Getter
    @Setter
    public static class Admin {

        private String secretKey;
    }


    // ==================== CORS Configuration ====================

    @Getter
    @Setter
    public static class Cors {

        private List<String> allowedOrigins = new ArrayList<>();
    }


    // ==================== Cloudinary Configuration ====================

    @Getter
    @Setter
    public static class Cloudinary {

        private String cloudName;

        private String apiKey;

        private String apiSecret;
    }
}