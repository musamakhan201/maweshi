package com.maweshi.controller;

import com.maweshi.dto.VaccinationRecordRequest;
import com.maweshi.dto.VaccinationRecordResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.VaccinationRecordService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/farms/{farmId}/animals/{animalId}/vaccinations")
@RequiredArgsConstructor
@Tag(name = "Vaccinations", description = "Animal vaccination record APIs")
public class VaccinationRecordController {

    private final VaccinationRecordService vaccinationRecordService;

    @PostMapping
    public ResponseEntity<VaccinationRecordResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @Valid @RequestBody VaccinationRecordRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vaccinationRecordService.create(principal.getId(), farmId, animalId, request));
    }

    @GetMapping
    public ResponseEntity<List<VaccinationRecordResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId
    ) {
        return ResponseEntity.ok(vaccinationRecordService.getAll(principal.getId(), farmId, animalId));
    }

    @GetMapping("/{recordId}")
    public ResponseEntity<VaccinationRecordResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID recordId
    ) {
        return ResponseEntity.ok(vaccinationRecordService.getById(principal.getId(), farmId, animalId, recordId));
    }

    @PutMapping("/{recordId}")
    public ResponseEntity<VaccinationRecordResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID recordId,
            @Valid @RequestBody VaccinationRecordRequest request
    ) {
        return ResponseEntity.ok(
                vaccinationRecordService.update(principal.getId(), farmId, animalId, recordId, request)
        );
    }

    @DeleteMapping("/{recordId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID recordId
    ) {
        vaccinationRecordService.delete(principal.getId(), farmId, animalId, recordId);
        return ResponseEntity.noContent().build();
    }
}
