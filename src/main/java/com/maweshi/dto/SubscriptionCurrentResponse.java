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
@Schema(description = "Current subscription plan and active animal usage")
public class SubscriptionCurrentResponse {

    @Schema(example = "FREE")
    private SubscriptionPlan subscriptionPlan;

    @Schema(description = "Maximum active animals allowed; null means unlimited", example = "10")
    private Integer animalLimit;

    @Schema(description = "Active animals currently registered across all farms", example = "3")
    private long activeAnimalsUsed;

    @Schema(description = "Remaining active animal slots; null means unlimited", example = "7")
    private Integer activeAnimalsRemaining;
}
