package com.maweshi.service.ai;

import com.maweshi.entity.User;

public interface AiDailyLimitResolver {

    int resolveDailyLimit(User user);
}
