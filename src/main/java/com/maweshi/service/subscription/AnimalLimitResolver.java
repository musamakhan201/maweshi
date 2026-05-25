package com.maweshi.service.subscription;

import com.maweshi.entity.User;

public interface AnimalLimitResolver {

    /**
     * Returns the active animal limit for the user, or null when unlimited.
     */
    Integer resolveAnimalLimit(User user);
}
