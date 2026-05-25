package com.maweshi.service;

import com.maweshi.dto.AnimalProfitResponse;
import com.maweshi.entity.Animal;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.repository.AnimalExpenseRepository;
import com.maweshi.repository.AnimalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnimalReportService {

    private final AnimalRepository animalRepository;
    private final AnimalExpenseRepository expenseRepository;

    @Transactional(readOnly = true)
    public AnimalProfitResponse getAnimalProfit(UUID ownerId, UUID animalId) {
        Animal animal = animalRepository.findByIdAndOwnerId(animalId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Animal not found or access denied"));

        BigDecimal currentEstimatedValue = defaultZero(animal.getCurrentEstimatedValue());
        BigDecimal purchasePrice = defaultZero(animal.getPurchasePrice());
        BigDecimal totalExpenses = expenseRepository.sumTotalExpensesByAnimalIdAndOwnerId(animalId, ownerId);
        BigDecimal profit = currentEstimatedValue.subtract(purchasePrice).subtract(totalExpenses);

        return AnimalProfitResponse.builder()
                .animalId(animal.getId())
                .animalName(animal.getName())
                .tagNumber(animal.getTagNumber())
                .farmId(animal.getFarm().getId())
                .currentEstimatedValue(currentEstimatedValue)
                .purchasePrice(purchasePrice)
                .totalExpenses(totalExpenses)
                .profit(profit)
                .build();
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
