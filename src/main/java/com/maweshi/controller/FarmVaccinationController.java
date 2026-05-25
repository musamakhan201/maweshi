package com.maweshi.controller;

import com.maweshi.dto.VaccinationRecordResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.VaccinationRecordService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/farms/{farmId}/vaccinations")
@RequiredArgsConstructor
@Tag(name = "Farm Vaccinations", description = "Farm-level vaccination APIs")
public class FarmVaccinationController {

    private final VaccinationRecordService vaccinationRecordService;

    @GetMapping("/upcoming")
    public ResponseEntity<List<VaccinationRecordResponse>> getUpcoming(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId
    ) {
        return ResponseEntity.ok(vaccinationRecordService.getUpcoming(principal.getId(), farmId));
    }
}
