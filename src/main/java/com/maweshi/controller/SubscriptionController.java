package com.maweshi.controller;

import com.maweshi.dto.SubscriptionCurrentResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/subscription")
@RequiredArgsConstructor
@Tag(name = "Subscription", description = "Subscription plan and usage APIs")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @Operation(
            summary = "Get current subscription",
            description = """
                    Returns the authenticated user's subscription plan, active animal limit, \
                    current usage, and remaining capacity across all farms.
                    """,
            responses = @ApiResponse(
                    responseCode = "200",
                    description = "Current subscription details",
                    content = @Content(schema = @Schema(implementation = SubscriptionCurrentResponse.class))
            )
    )
    @GetMapping("/current")
    public ResponseEntity<SubscriptionCurrentResponse> getCurrent(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(subscriptionService.getCurrentSubscription(principal.getId()));
    }

    @Operation(
            summary = "Upgrade to Premium",
            description = """
                    Manually upgrades the authenticated user to the Premium plan. \
                    Premium users can manage unlimited active animals.
                    """,
            responses = @ApiResponse(
                    responseCode = "200",
                    description = "Updated subscription details",
                    content = @Content(schema = @Schema(implementation = SubscriptionCurrentResponse.class))
            )
    )
    @PutMapping("/upgrade")
    public ResponseEntity<SubscriptionCurrentResponse> upgrade(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(subscriptionService.upgradeToPremium(principal.getId()));
    }
}
