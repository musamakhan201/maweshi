package com.maweshi.controller;

import com.maweshi.dto.FarmDashboardResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.FarmDashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/farms/{farmId}/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Farm dashboard summary APIs")
public class FarmDashboardController {

    private final FarmDashboardService farmDashboardService;

    @GetMapping
    public ResponseEntity<FarmDashboardResponse> getFarmSummary(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId
    ) {
        return ResponseEntity.ok(farmDashboardService.getFarmSummary(principal.getId(), farmId));
    }
}
