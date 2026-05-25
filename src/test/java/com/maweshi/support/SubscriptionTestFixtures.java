package com.maweshi.support;

import com.maweshi.dto.AnimalRequest;
import com.maweshi.dto.FarmRequest;
import com.maweshi.entity.AccountStatus;
import com.maweshi.entity.AnimalGender;
import com.maweshi.entity.AnimalStatus;
import com.maweshi.entity.AnimalType;
import com.maweshi.entity.Farm;
import com.maweshi.entity.FarmType;
import com.maweshi.entity.PromoCode;
import com.maweshi.entity.Role;
import com.maweshi.entity.SubscriptionPlan;
import com.maweshi.entity.User;
import com.maweshi.repository.FarmRepository;
import com.maweshi.repository.PromoCodeRepository;
import com.maweshi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SubscriptionTestFixtures {

    private final UserRepository userRepository;
    private final FarmRepository farmRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final PasswordEncoder passwordEncoder;

    public TestUserContext createUserWithFarm(SubscriptionPlan plan) {
        return createUserWithFarm(Role.USER, plan);
    }

    public TestUserContext createUserWithFarm(Role role, SubscriptionPlan plan) {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        User user = userRepository.save(User.builder()
                .name(role == Role.ADMIN ? "Test Admin" : "Test Farmer")
                .phoneNumber("+92300" + suffix.replace("-", "").substring(0, 7))
                .email((role == Role.ADMIN ? "admin-" : "farmer-") + suffix + "@maweshi.test")
                .password(passwordEncoder.encode("password123"))
                .role(role)
                .accountStatus(AccountStatus.ACTIVE)
                .subscriptionPlan(plan)
                .build());

        Farm farm = farmRepository.save(Farm.builder()
                .name("Test Farm " + suffix)
                .location("Lahore")
                .ownerName(user.getName())
                .phoneNumber(user.getPhoneNumber())
                .description("Subscription test farm")
                .farmType(FarmType.MIXED)
                .owner(user)
                .build());

        return new TestUserContext(user.getId(), farm.getId(), user.getEmail(), "password123");
    }

    public PromoCode savePromoCode(
            String code,
            Instant validFrom,
            Instant validUntil,
            int maxUses,
            boolean active
    ) {
        return promoCodeRepository.save(PromoCode.builder()
                .code(code.toUpperCase())
                .description("Test promo code")
                .planToGrant(SubscriptionPlan.PREMIUM)
                .validFrom(validFrom)
                .validUntil(validUntil)
                .maxUses(maxUses)
                .usedCount(0)
                .active(active)
                .build());
    }

    public PromoCode saveValidPromoCode(String code) {
        Instant now = Instant.now();
        return savePromoCode(code, now.minusSeconds(60), now.plusSeconds(3600), 100, true);
    }

    public FarmRequest sampleFarmRequest() {
        return FarmRequest.builder()
                .name("Ignored")
                .location("Lahore")
                .ownerName("Owner")
                .phoneNumber("+923001112233")
                .farmType(FarmType.MIXED)
                .build();
    }

    public AnimalRequest activeAnimalRequest(String tagNumber) {
        return AnimalRequest.builder()
                .name("Animal " + tagNumber)
                .tagNumber(tagNumber)
                .animalType(AnimalType.COW)
                .breed("Sahiwal")
                .gender(AnimalGender.FEMALE)
                .status(AnimalStatus.ACTIVE)
                .isPregnant(false)
                .build();
    }

    public AnimalRequest animalRequestWithStatus(String tagNumber, AnimalStatus status) {
        AnimalRequest request = activeAnimalRequest(tagNumber);
        request.setStatus(status);
        return request;
    }

    public record TestUserContext(UUID userId, UUID farmId, String email, String password) {
    }
}
