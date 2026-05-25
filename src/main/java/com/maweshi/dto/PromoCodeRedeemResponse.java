package com.maweshi.dto;

import com.maweshi.entity.SubscriptionPlan;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Promo code redemption result")
public class PromoCodeRedeemResponse {

    @Schema(example = "Promo code applied successfully")
    private String message;

    @Schema(example = "PREMIUM")
    private SubscriptionPlan subscriptionPlan;
}
