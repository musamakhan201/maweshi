package com.maweshi.config;

import com.cloudinary.Cloudinary;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableConfigurationProperties(CloudinaryProperties.class)
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary(CloudinaryProperties properties) {
        if (StringUtils.hasText(properties.getUrl())) {
            return new Cloudinary(properties.getUrl());
        }

        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", requireProperty(properties.getCloudName(), "CLOUDINARY_CLOUD_NAME"));
        config.put("api_key", requireProperty(properties.getApiKey(), "CLOUDINARY_API_KEY"));
        config.put("api_secret", requireProperty(properties.getApiSecret(), "CLOUDINARY_API_SECRET"));
        config.put("secure", "true");
        return new Cloudinary(config);
    }

    private String requireProperty(String value, String propertyName) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException(
                    "Missing Cloudinary configuration. Set CLOUDINARY_URL or " + propertyName
            );
        }
        return value;
    }
}
