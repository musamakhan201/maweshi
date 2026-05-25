package com.maweshi.controller;

import com.maweshi.dto.ExpenseRequest;
import com.maweshi.dto.ExpenseResponse;
import com.maweshi.dto.ExpenseTotalResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.AnimalExpenseService;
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
@RequestMapping("/api/farms/{farmId}/animals/{animalId}/expenses")
@RequiredArgsConstructor
@Tag(name = "Animal Expenses", description = "Animal expense tracking APIs")
public class AnimalExpenseController {

    private final AnimalExpenseService expenseService;

    @PostMapping
    public ResponseEntity<ExpenseResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @Valid @RequestBody ExpenseRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.create(principal.getId(), farmId, animalId, request));
    }

    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId
    ) {
        return ResponseEntity.ok(expenseService.getAll(principal.getId(), farmId, animalId));
    }

    @GetMapping("/total")
    public ResponseEntity<ExpenseTotalResponse> getTotal(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId
    ) {
        return ResponseEntity.ok(expenseService.getTotal(principal.getId(), farmId, animalId));
    }

    @GetMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID expenseId
    ) {
        return ResponseEntity.ok(expenseService.getById(principal.getId(), farmId, animalId, expenseId));
    }

    @PutMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID expenseId,
            @Valid @RequestBody ExpenseRequest request
    ) {
        return ResponseEntity.ok(expenseService.update(principal.getId(), farmId, animalId, expenseId, request));
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId,
            @PathVariable UUID expenseId
    ) {
        expenseService.delete(principal.getId(), farmId, animalId, expenseId);
        return ResponseEntity.noContent().build();
    }
}
