package com.maweshi.service;

import com.maweshi.dto.PromoCodeCreateRequest;
import com.maweshi.dto.PromoCodeRedeemRequest;
import com.maweshi.dto.PromoCodeRedeemResponse;
import com.maweshi.dto.PromoCodeResponse;
import com.maweshi.entity.PromoCode;
import com.maweshi.entity.User;
import com.maweshi.entity.UserPromoCode;
import com.maweshi.exception.BadRequestException;
import com.maweshi.exception.ConflictException;
import com.maweshi.exception.ResourceNotFoundException;
import com.maweshi.mapper.PromoCodeMapper;
import com.maweshi.repository.PromoCodeRepository;
import com.maweshi.repository.UserPromoCodeRepository;
import com.maweshi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PromoCodeService {

    private static final String SUCCESS_MESSAGE = "Promo code applied successfully";

    private final PromoCodeRepository promoCodeRepository;
    private final UserPromoCodeRepository userPromoCodeRepository;
    private final UserRepository userRepository;
    private final PromoCodeMapper promoCodeMapper;

    @Transactional
    public PromoCodeRedeemResponse redeem(UUID userId, PromoCodeRedeemRequest request) {
        String normalizedCode = normalizeCode(request.getCode());
        PromoCode promoCode = promoCodeRepository.findByCodeIgnoreCaseForUpdate(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException("Promo code not found"));

        validateRedeemable(promoCode, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setSubscriptionPlan(promoCode.getPlanToGrant());
        userRepository.save(user);

        promoCode.setUsedCount(promoCode.getUsedCount() + 1);
        promoCodeRepository.save(promoCode);

        try {
            userPromoCodeRepository.save(UserPromoCode.builder()
                    .user(user)
                    .promoCode(promoCode)
                    .redeemedAt(Instant.now())
                    .build());
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("You have already redeemed this promo code");
        }

        return PromoCodeRedeemResponse.builder()
                .message(SUCCESS_MESSAGE)
                .subscriptionPlan(user.getSubscriptionPlan())
                .build();
    }

    @Transactional
    public PromoCodeResponse create(PromoCodeCreateRequest request) {
        validateCreateRequest(request);

        String normalizedCode = normalizeCode(request.getCode());
        if (promoCodeRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new ConflictException("Promo code already exists");
        }

        PromoCode promoCode = PromoCode.builder()
                .code(normalizedCode)
                .description(request.getDescription())
                .planToGrant(request.getPlanToGrant())
                .validFrom(request.getValidFrom())
                .validUntil(request.getValidUntil())
                .maxUses(request.getMaxUses())
                .usedCount(0)
                .active(request.getActive() == null || request.getActive())
                .build();

        return promoCodeMapper.toResponse(promoCodeRepository.save(promoCode));
    }

    @Transactional(readOnly = true)
    public List<PromoCodeResponse> getAll() {
        return promoCodeRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(promoCodeMapper::toResponse)
                .toList();
    }

    @Transactional
    public PromoCodeResponse disable(UUID promoCodeId) {
        PromoCode promoCode = promoCodeRepository.findById(promoCodeId)
                .orElseThrow(() -> new ResourceNotFoundException("Promo code not found with id: " + promoCodeId));

        promoCode.setActive(false);
        return promoCodeMapper.toResponse(promoCodeRepository.save(promoCode));
    }

    private void validateRedeemable(PromoCode promoCode, UUID userId) {
        if (!promoCode.isActive()) {
            throw new BadRequestException("Promo code is not active");
        }

        Instant now = Instant.now();
        if (now.isBefore(promoCode.getValidFrom())) {
            throw new BadRequestException("Promo code is not yet valid");
        }
        if (now.isAfter(promoCode.getValidUntil())) {
            throw new BadRequestException("Promo code has expired");
        }
        if (promoCode.getUsedCount() >= promoCode.getMaxUses()) {
            throw new BadRequestException("Promo code has reached maximum uses");
        }
        if (userPromoCodeRepository.existsByUserIdAndPromoCodeId(userId, promoCode.getId())) {
            throw new ConflictException("You have already redeemed this promo code");
        }
    }

    private void validateCreateRequest(PromoCodeCreateRequest request) {
        if (!request.getValidUntil().isAfter(request.getValidFrom())) {
            throw new BadRequestException("Valid until must be after valid from");
        }
    }

    private String normalizeCode(String code) {
        if (!StringUtils.hasText(code)) {
            throw new BadRequestException("Promo code is required");
        }
        return code.trim().toUpperCase();
    }
}
