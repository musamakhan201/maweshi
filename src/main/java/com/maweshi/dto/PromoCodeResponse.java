package com.maweshi.dto;

import com.maweshi.entity.SubscriptionPlan;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Promo code details")
public class PromoCodeResponse {

    private UUID id;

    @Schema(example = "FREEPREMIUM")
    private String code;

    private String description;

    private SubscriptionPlan planToGrant;

    private Instant validFrom;

    private Instant validUntil;

    private int maxUses;

    private int usedCount;

    private boolean active;

    private Instant createdAt;

    private Instant updatedAt;
}
