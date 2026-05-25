package com.maweshi.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    private String model = "gpt-5.2";

    private Long maxTokens;

    private RateLimit rateLimit = new RateLimit();

    @Getter
    @Setter
    public static class RateLimit {

        private int freeDailyLimit = 20;

        private int premiumDailyLimit = 200;

        private String zone = "Asia/Karachi";
    }
}
