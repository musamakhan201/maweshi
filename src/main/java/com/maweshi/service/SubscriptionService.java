package com.maweshi.service;

import com.maweshi.dto.SubscriptionCurrentResponse;
import com.maweshi.entity.AnimalStatus;
import com.maweshi.entity.SubscriptionPlan;
import com.maweshi.entity.User;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.exception.ResourceNotFoundException;
import com.maweshi.repository.AnimalRepository;
import com.maweshi.repository.UserRepository;
import com.maweshi.service.subscription.AnimalLimitResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    public static final String FREE_ANIMAL_LIMIT_MESSAGE =
            "Free plan allows only 10 animals. Please upgrade to Premium.";

    private final UserRepository userRepository;
    private final AnimalRepository animalRepository;
    private final AnimalLimitResolver animalLimitResolver;

    @Transactional(readOnly = true)
    public SubscriptionCurrentResponse getCurrentSubscription(UUID userId) {
        User user = getUser(userId);
        return buildCurrentSubscription(user);
    }

    @Transactional
    public SubscriptionCurrentResponse upgradeToPremium(UUID userId) {
        User user = getUser(userId);
        user.setSubscriptionPlan(SubscriptionPlan.PREMIUM);
        userRepository.save(user);
        return buildCurrentSubscription(user);
    }

    @Transactional(readOnly = true)
    public void assertCanAddActiveAnimal(UUID ownerId) {
        User user = getUser(ownerId);
        Integer animalLimit = animalLimitResolver.resolveAnimalLimit(user);

        if (animalLimit == null) {
            return;
        }

        long activeAnimals = animalRepository.countActiveByOwnerId(ownerId, AnimalStatus.ACTIVE);
        if (activeAnimals >= animalLimit) {
            throw new ForbiddenException(FREE_ANIMAL_LIMIT_MESSAGE);
        }
    }

    private SubscriptionCurrentResponse buildCurrentSubscription(User user) {
        long activeAnimalsUsed = animalRepository.countActiveByOwnerId(user.getId(), AnimalStatus.ACTIVE);
        Integer animalLimit = animalLimitResolver.resolveAnimalLimit(user);
        Integer activeAnimalsRemaining = animalLimit == null
                ? null
                : Math.max(0, animalLimit - (int) activeAnimalsUsed);

        return SubscriptionCurrentResponse.builder()
                .subscriptionPlan(user.getSubscriptionPlan())
                .animalLimit(animalLimit)
                .activeAnimalsUsed(activeAnimalsUsed)
                .activeAnimalsRemaining(activeAnimalsRemaining)
                .build();
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}
