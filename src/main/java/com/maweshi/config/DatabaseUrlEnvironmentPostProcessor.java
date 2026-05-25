package com.maweshi.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Converts {@code DATABASE_URL} (postgres/postgresql://...) into Spring datasource properties.
 * Supports Neon, Render Postgres, and other hosted PostgreSQL providers.
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor {

    private static final String DATABASE_URL = "DATABASE_URL";
    private static final String DB_URL = "DB_URL";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String databaseUrl = environment.getProperty(DATABASE_URL);
        if (!StringUtils.hasText(databaseUrl) || StringUtils.hasText(environment.getProperty(DB_URL))) {
            return;
        }

        Map<String, Object> properties = parseDatabaseUrl(databaseUrl);
        environment.getPropertySources().addFirst(new MapPropertySource("databaseUrl", properties));
    }

    static Map<String, Object> parseDatabaseUrl(String databaseUrl) {
        if (databaseUrl.startsWith("jdbc:")) {
            return Map.of(DB_URL, appendSslModeIfMissing(databaseUrl));
        }

        URI uri = URI.create(databaseUrl.replaceFirst("^postgres://", "postgresql://"));
        if (!StringUtils.hasText(uri.getHost()) || !StringUtils.hasText(uri.getPath())) {
            throw new IllegalStateException("Invalid DATABASE_URL format");
        }

        String userInfo = uri.getUserInfo();
        if (!StringUtils.hasText(userInfo) || !userInfo.contains(":")) {
            throw new IllegalStateException("DATABASE_URL must include username and password");
        }

        int separatorIndex = userInfo.indexOf(':');
        String username = decodeComponent(userInfo.substring(0, separatorIndex));
        String password = decodeComponent(userInfo.substring(separatorIndex + 1));

        int port = uri.getPort() > 0 ? uri.getPort() : 5432;
        String databaseName = uri.getPath().startsWith("/") ? uri.getPath().substring(1) : uri.getPath();
        StringBuilder jdbcUrl = new StringBuilder()
                .append("jdbc:postgresql://")
                .append(uri.getHost())
                .append(":")
                .append(port)
                .append("/")
                .append(databaseName);
        if (StringUtils.hasText(uri.getRawQuery())) {
            jdbcUrl.append("?").append(uri.getRawQuery());
        }

        Map<String, Object> properties = new HashMap<>();
        properties.put(DB_URL, appendSslModeIfMissing(jdbcUrl.toString()));
        properties.put("DB_USERNAME", username);
        properties.put("DB_PASSWORD", password);
        return properties;
    }

    private static String appendSslModeIfMissing(String jdbcUrl) {
        if (jdbcUrl.contains("sslmode=")) {
            return jdbcUrl;
        }
        return jdbcUrl + (jdbcUrl.contains("?") ? "&" : "?") + "sslmode=require";
    }

    private static String decodeComponent(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
