package com.maweshi.service.subscription;

import com.maweshi.config.SubscriptionProperties;
import com.maweshi.entity.SubscriptionPlan;
import com.maweshi.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubscriptionPlanAnimalLimitResolver implements AnimalLimitResolver {

    private final SubscriptionProperties subscriptionProperties;

    @Override
    public Integer resolveAnimalLimit(User user) {
        return switch (user.getSubscriptionPlan()) {
            case FREE -> subscriptionProperties.getFreeAnimalLimit();
            case PREMIUM -> null;
        };
    }
}
