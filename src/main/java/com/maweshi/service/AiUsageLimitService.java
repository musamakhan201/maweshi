package com.maweshi.service;

import com.maweshi.config.AiProperties;
import com.maweshi.entity.AiDailyUsage;
import com.maweshi.entity.User;
import com.maweshi.exception.RateLimitExceededException;
import com.maweshi.exception.ResourceNotFoundException;
import com.maweshi.repository.AiDailyUsageRepository;
import com.maweshi.repository.UserRepository;
import com.maweshi.service.ai.AiDailyLimitResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AiUsageLimitService {

    private final UserRepository userRepository;
    private final AiDailyUsageRepository usageRepository;
    private final AiDailyLimitResolver dailyLimitResolver;
    private final AiProperties aiProperties;

    @Transactional
    public void consumeQuestion(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        int dailyLimit = dailyLimitResolver.resolveDailyLimit(user);
        LocalDate usageDate = currentUsageDate();
        AiDailyUsage usage = findOrCreateUsage(user, userId, usageDate);

        if (usage.getQuestionCount() >= dailyLimit) {
            throw new RateLimitExceededException(
                    "Daily AI question limit reached (" + dailyLimit + "). Please try again tomorrow."
            );
        }

        usage.setQuestionCount(usage.getQuestionCount() + 1);
        usageRepository.save(usage);
    }

    private AiDailyUsage findOrCreateUsage(User user, UUID userId, LocalDate usageDate) {
        for (int attempt = 0; attempt < 2; attempt++) {
            var existingUsage = usageRepository.findByUserIdAndUsageDateForUpdate(userId, usageDate);
            if (existingUsage.isPresent()) {
                return existingUsage.get();
            }

            try {
                return usageRepository.saveAndFlush(AiDailyUsage.builder()
                        .user(user)
                        .usageDate(usageDate)
                        .questionCount(0)
                        .build());
            } catch (DataIntegrityViolationException ex) {
                if (attempt == 1) {
                    throw ex;
                }
            }
        }

        throw new IllegalStateException("Unable to resolve AI usage record for user: " + userId);
    }

    private LocalDate currentUsageDate() {
        return LocalDate.now(ZoneId.of(aiProperties.getRateLimit().getZone()));
    }
}
