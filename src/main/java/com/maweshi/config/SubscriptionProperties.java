package com.maweshi.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "subscription")
public class SubscriptionProperties {

    private int freeAnimalLimit = 10;
}
