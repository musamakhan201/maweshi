package com.maweshi.controller;

import com.maweshi.dto.AnimalRequest;
import com.maweshi.dto.AnimalResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.AnimalService;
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
@RequestMapping("/api/farms/{farmId}/animals")
@RequiredArgsConstructor
@Tag(name = "Animals", description = "Animal CRUD APIs")
public class AnimalController {

    private final AnimalService animalService;

    @PostMapping
    public ResponseEntity<AnimalResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @Valid @RequestBody AnimalRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(animalService.create(principal.getId(), farmId, request));
    }

    @GetMapping
    public ResponseEntity<List<AnimalResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId
    ) {
        return ResponseEntity.ok(animalService.getAllByFarm(principal.getId(), farmId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnimalResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(animalService.getById(principal.getId(), farmId, id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AnimalResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID id,
            @Valid @RequestBody AnimalRequest request
    ) {
        return ResponseEntity.ok(animalService.update(principal.getId(), farmId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID id
    ) {
        animalService.delete(principal.getId(), farmId, id);
        return ResponseEntity.noContent().build();
    }
}
