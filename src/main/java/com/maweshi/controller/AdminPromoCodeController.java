package com.maweshi.controller;

import com.maweshi.dto.PromoCodeCreateRequest;
import com.maweshi.dto.PromoCodeResponse;
import com.maweshi.service.PromoCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/promo-codes")
@RequiredArgsConstructor
@Tag(name = "Admin Promo Codes", description = "Admin APIs for managing promo codes")
public class AdminPromoCodeController {

    private final PromoCodeService promoCodeService;

    @Operation(
            summary = "Create a promo code",
            description = "Creates a new promo code. Admin access only.",
            responses = @ApiResponse(
                    responseCode = "201",
                    description = "Promo code created",
                    content = @Content(schema = @Schema(implementation = PromoCodeResponse.class))
            )
    )
    @PostMapping("/create")
    public ResponseEntity<PromoCodeResponse> create(@Valid @RequestBody PromoCodeCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(promoCodeService.create(request));
    }

    @Operation(
            summary = "List promo codes",
            description = "Returns all promo codes ordered by newest first. Admin access only.",
            responses = @ApiResponse(
                    responseCode = "200",
                    description = "Promo code list",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = PromoCodeResponse.class)))
            )
    )
    @GetMapping
    public ResponseEntity<List<PromoCodeResponse>> getAll() {
        return ResponseEntity.ok(promoCodeService.getAll());
    }

    @Operation(
            summary = "Disable a promo code",
            description = "Marks a promo code as inactive so it can no longer be redeemed. Admin access only.",
            responses = @ApiResponse(
                    responseCode = "200",
                    description = "Promo code disabled",
                    content = @Content(schema = @Schema(implementation = PromoCodeResponse.class))
            )
    )
    @PutMapping("/{id}/disable")
    public ResponseEntity<PromoCodeResponse> disable(@PathVariable UUID id) {
        return ResponseEntity.ok(promoCodeService.disable(id));
    }
}
