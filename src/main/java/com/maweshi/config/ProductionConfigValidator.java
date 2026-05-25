package com.maweshi.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@Profile("prod")
public class ProductionConfigValidator {

    private static final String DEFAULT_JWT_SECRET = "maweshi-dev-secret-key-for-jwt-auth!!";

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${cloudinary.url:}")
    private String cloudinaryUrl;

    @PostConstruct
    void validate() {
        if (!StringUtils.hasText(jwtSecret)
                || DEFAULT_JWT_SECRET.equals(jwtSecret)
                || jwtSecret.length() < 32) {
            throw new IllegalStateException(
                    "Production requires a strong JWT_SECRET environment variable (minimum 32 characters)"
            );
        }

        if (!StringUtils.hasText(cloudinaryUrl)) {
            throw new IllegalStateException(
                    "Production requires CLOUDINARY_URL to be set"
            );
        }
    }
}
