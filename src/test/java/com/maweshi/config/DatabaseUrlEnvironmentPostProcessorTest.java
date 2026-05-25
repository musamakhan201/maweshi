package com.maweshi.config;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DatabaseUrlEnvironmentPostProcessorTest {

    @Test
    void parseDatabaseUrl_convertsNeonPostgresUrlWithSslQueryParam() {
        Map<String, Object> properties = DatabaseUrlEnvironmentPostProcessor.parseDatabaseUrl(
                "postgresql://maweshi:secret@ep-example-123456.ap-southeast-1.aws.neon.tech/neondb?sslmode=require"
        );

        assertThat(properties.get("DB_URL"))
                .isEqualTo("jdbc:postgresql://ep-example-123456.ap-southeast-1.aws.neon.tech:5432/neondb?sslmode=require");
        assertThat(properties.get("DB_USERNAME")).isEqualTo("maweshi");
        assertThat(properties.get("DB_PASSWORD")).isEqualTo("secret");
    }

    @Test
    void parseDatabaseUrl_convertsRenderPostgresUrl() {
        Map<String, Object> properties = DatabaseUrlEnvironmentPostProcessor.parseDatabaseUrl(
                "postgres://maweshi:secret@dpg-example-a.singapore-postgres.render.com:5432/maweshi"
        );

        assertThat(properties.get("DB_URL"))
                .isEqualTo("jdbc:postgresql://dpg-example-a.singapore-postgres.render.com:5432/maweshi?sslmode=require");
        assertThat(properties.get("DB_USERNAME")).isEqualTo("maweshi");
        assertThat(properties.get("DB_PASSWORD")).isEqualTo("secret");
    }

    @Test
    void parseDatabaseUrl_preservesExistingJdbcUrlAndSslMode() {
        Map<String, Object> properties = DatabaseUrlEnvironmentPostProcessor.parseDatabaseUrl(
                "jdbc:postgresql://localhost:5432/maweshi?sslmode=disable"
        );

        assertThat(properties.get("DB_URL"))
                .isEqualTo("jdbc:postgresql://localhost:5432/maweshi?sslmode=disable");
    }
}
