package com.maweshi.controller;

import com.maweshi.dto.AnimalProfitResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.AnimalReportService;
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
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Reporting and analytics APIs")
public class ReportController {

    private final AnimalReportService animalReportService;

    @GetMapping("/animals/{animalId}/profit")
    public ResponseEntity<AnimalProfitResponse> getAnimalProfit(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID animalId
    ) {
        return ResponseEntity.ok(animalReportService.getAnimalProfit(principal.getId(), animalId));
    }
}
