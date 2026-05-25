package com.maweshi.service;

import com.maweshi.dto.ExpenseRequest;
import com.maweshi.dto.ExpenseResponse;
import com.maweshi.dto.ExpenseTotalResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.AnimalExpense;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.mapper.AnimalExpenseMapper;
import com.maweshi.repository.AnimalExpenseRepository;
import com.maweshi.repository.AnimalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnimalExpenseService {

    private final AnimalExpenseRepository expenseRepository;
    private final AnimalRepository animalRepository;
    private final AnimalExpenseMapper expenseMapper;
    private final AnimalTimelineService timelineService;

    @Transactional
    public ExpenseResponse create(UUID ownerId, UUID farmId, UUID animalId, ExpenseRequest request) {
        Animal animal = getOwnedAnimal(ownerId, farmId, animalId);
        AnimalExpense expense = expenseMapper.toEntity(request, animal);
        AnimalExpense saved = expenseRepository.save(expense);
        timelineService.recordExpenseAdded(animal, saved);
        return expenseMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getAll(UUID ownerId, UUID farmId, UUID animalId) {
        getOwnedAnimal(ownerId, farmId, animalId);

        return expenseRepository.findByAnimalIdAndOwnerId(animalId, farmId, ownerId).stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getById(UUID ownerId, UUID farmId, UUID animalId, UUID expenseId) {
        AnimalExpense expense = getOwnedExpense(ownerId, farmId, animalId, expenseId);
        return expenseMapper.toResponse(expense);
    }

    @Transactional
    public ExpenseResponse update(UUID ownerId, UUID farmId, UUID animalId, UUID expenseId, ExpenseRequest request) {
        AnimalExpense expense = getOwnedExpense(ownerId, farmId, animalId, expenseId);
        expenseMapper.updateEntity(expense, request);
        return expenseMapper.toResponse(expense);
    }

    @Transactional
    public void delete(UUID ownerId, UUID farmId, UUID animalId, UUID expenseId) {
        AnimalExpense expense = getOwnedExpense(ownerId, farmId, animalId, expenseId);
        expenseRepository.delete(expense);
    }

    @Transactional(readOnly = true)
    public ExpenseTotalResponse getTotal(UUID ownerId, UUID farmId, UUID animalId) {
        getOwnedAnimal(ownerId, farmId, animalId);

        return ExpenseTotalResponse.builder()
                .animalId(animalId)
                .totalAmount(expenseRepository.sumAmountByAnimalIdAndOwnerId(animalId, farmId, ownerId))
                .build();
    }

    private Animal getOwnedAnimal(UUID ownerId, UUID farmId, UUID animalId) {
        return animalRepository.findByIdAndFarmIdAndOwnerId(animalId, farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Animal not found or access denied"));
    }

    private AnimalExpense getOwnedExpense(UUID ownerId, UUID farmId, UUID animalId, UUID expenseId) {
        return expenseRepository.findByIdAndAnimalIdAndOwnerId(expenseId, animalId, farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Expense not found or access denied"));
    }
}
