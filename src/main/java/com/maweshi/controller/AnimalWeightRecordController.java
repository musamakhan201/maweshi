package com.maweshi.controller;

import com.maweshi.dto.WeightRecordRequest;
import com.maweshi.dto.WeightRecordResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.AnimalWeightRecordService;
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
@RequestMapping("/api/farms/{farmId}/animals/{animalId}/weights")
@RequiredArgsConstructor
@Tag(name = "Animal Weights", description = "Animal weight tracking APIs")
public class AnimalWeightRecordController {

    private final AnimalWeightRecordService weightRecordService;

    @PostMapping
    public ResponseEntity<WeightRecordResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @Valid @RequestBody WeightRecordRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(weightRecordService.create(principal.getId(), farmId, animalId, request));
    }

    @GetMapping
    public ResponseEntity<List<WeightRecordResponse>> getHistory(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId
    ) {
        return ResponseEntity.ok(weightRecordService.getHistory(principal.getId(), farmId, animalId));
    }

    @GetMapping("/{recordId}")
    public ResponseEntity<WeightRecordResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID recordId
    ) {
        return ResponseEntity.ok(weightRecordService.getById(principal.getId(), farmId, animalId, recordId));
    }

    @PutMapping("/{recordId}")
    public ResponseEntity<WeightRecordResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID recordId,
            @Valid @RequestBody WeightRecordRequest request
    ) {
        return ResponseEntity.ok(weightRecordService.update(principal.getId(), farmId, animalId, recordId, request));
    }

    @DeleteMapping("/{recordId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID recordId
    ) {
        weightRecordService.delete(principal.getId(), farmId, animalId, recordId);
        return ResponseEntity.noContent().build();
    }
}
