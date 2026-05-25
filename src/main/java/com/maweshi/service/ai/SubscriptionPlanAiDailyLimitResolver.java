package com.maweshi.service.ai;

import com.maweshi.config.AiProperties;
import com.maweshi.entity.SubscriptionPlan;
import com.maweshi.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubscriptionPlanAiDailyLimitResolver implements AiDailyLimitResolver {

    private final AiProperties aiProperties;

    @Override
    public int resolveDailyLimit(User user) {
        return switch (user.getSubscriptionPlan()) {
            case FREE -> aiProperties.getRateLimit().getFreeDailyLimit();
            case PREMIUM -> aiProperties.getRateLimit().getPremiumDailyLimit();
        };
    }
}
