package com.maweshi.controller;

import com.maweshi.dto.FarmRequest;
import com.maweshi.dto.FarmResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.FarmService;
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
@RequestMapping("/api/farms")
@RequiredArgsConstructor
@Tag(name = "Farms", description = "Farm CRUD APIs")
public class FarmController {

    private final FarmService farmService;

    @PostMapping
    public ResponseEntity<FarmResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody FarmRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(farmService.create(principal.getId(), request));
    }

    @GetMapping
    public ResponseEntity<List<FarmResponse>> getAll(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(farmService.getAllByOwner(principal.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FarmResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(farmService.getById(principal.getId(), id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FarmResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody FarmRequest request
    ) {
        return ResponseEntity.ok(farmService.update(principal.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id
    ) {
        farmService.delete(principal.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
