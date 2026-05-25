package com.maweshi.mapper;

import com.maweshi.dto.PromoCodeResponse;
import com.maweshi.entity.PromoCode;
import org.springframework.stereotype.Component;

@Component
public class PromoCodeMapper {

    public PromoCodeResponse toResponse(PromoCode promoCode) {
        if (promoCode == null) {
            return null;
        }

        return PromoCodeResponse.builder()
                .id(promoCode.getId())
                .code(promoCode.getCode())
                .description(promoCode.getDescription())
                .planToGrant(promoCode.getPlanToGrant())
                .validFrom(promoCode.getValidFrom())
                .validUntil(promoCode.getValidUntil())
                .maxUses(promoCode.getMaxUses())
                .usedCount(promoCode.getUsedCount())
                .active(promoCode.isActive())
                .createdAt(promoCode.getCreatedAt())
                .updatedAt(promoCode.getUpdatedAt())
                .build();
    }
}
