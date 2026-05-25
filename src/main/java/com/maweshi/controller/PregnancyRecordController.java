package com.maweshi.controller;

import com.maweshi.dto.PregnancyRecordRequest;
import com.maweshi.dto.PregnancyRecordResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.PregnancyRecordService;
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
@RequestMapping("/api/farms/{farmId}/animals/{animalId}/pregnancies")
@RequiredArgsConstructor
@Tag(name = "Pregnancy", description = "Animal pregnancy tracking APIs")
public class PregnancyRecordController {

    private final PregnancyRecordService pregnancyRecordService;

    @PostMapping
    public ResponseEntity<PregnancyRecordResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @Valid @RequestBody PregnancyRecordRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pregnancyRecordService.create(principal.getId(), farmId, animalId, request));
    }

    @GetMapping
    public ResponseEntity<List<PregnancyRecordResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId
    ) {
        return ResponseEntity.ok(pregnancyRecordService.getAll(principal.getId(), farmId, animalId));
    }

    @GetMapping("/{recordId}")
    public ResponseEntity<PregnancyRecordResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID recordId
    ) {
        return ResponseEntity.ok(pregnancyRecordService.getById(principal.getId(), farmId, animalId, recordId));
    }

    @PutMapping("/{recordId}")
    public ResponseEntity<PregnancyRecordResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID recordId,
            @Valid @RequestBody PregnancyRecordRequest request
    ) {
        return ResponseEntity.ok(
                pregnancyRecordService.update(principal.getId(), farmId, animalId, recordId, request)
        );
    }

    @DeleteMapping("/{recordId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID recordId
    ) {
        pregnancyRecordService.delete(principal.getId(), farmId, animalId, recordId);
        return ResponseEntity.noContent().build();
    }
}
