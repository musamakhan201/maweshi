package com.maweshi.dto;

import com.maweshi.entity.SubscriptionPlan;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromoCodeCreateRequest {

    @NotBlank
    @Size(max = 50)
    @Schema(example = "FREEPREMIUM")
    private String code;

    @Size(max = 255)
    @Schema(example = "Launch promo for free Premium access")
    private String description;

    @NotNull
    @Schema(example = "PREMIUM")
    private SubscriptionPlan planToGrant;

    @NotNull
    private Instant validFrom;

    @NotNull
    private Instant validUntil;

    @NotNull
    @Min(1)
    @Schema(example = "100")
    private Integer maxUses;

    @Builder.Default
    @Schema(example = "true")
    private Boolean active = true;
}
