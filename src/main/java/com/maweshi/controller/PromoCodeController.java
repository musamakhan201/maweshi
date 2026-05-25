package com.maweshi.controller;

import com.maweshi.dto.PromoCodeRedeemRequest;
import com.maweshi.dto.PromoCodeRedeemResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.PromoCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promo-codes")
@RequiredArgsConstructor
@Tag(name = "Promo Codes", description = "Promo code redemption APIs")
public class PromoCodeController {

    private final PromoCodeService promoCodeService;

    @Operation(
            summary = "Redeem a promo code",
            description = """
                    Redeems a valid promo code for the authenticated user. \
                    Each user can redeem a specific promo code only once.
                    """,
            responses = @ApiResponse(
                    responseCode = "200",
                    description = "Promo code redeemed successfully",
                    content = @Content(schema = @Schema(implementation = PromoCodeRedeemResponse.class))
            )
    )
    @PostMapping("/redeem")
    public ResponseEntity<PromoCodeRedeemResponse> redeem(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PromoCodeRedeemRequest request
    ) {
        return ResponseEntity.ok(promoCodeService.redeem(principal.getId(), request));
    }
}
