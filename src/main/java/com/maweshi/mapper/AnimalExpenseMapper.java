package com.maweshi.mapper;

import com.maweshi.dto.ExpenseRequest;
import com.maweshi.dto.ExpenseResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.AnimalExpense;
import org.springframework.stereotype.Component;

@Component
public class AnimalExpenseMapper {

    public AnimalExpense toEntity(ExpenseRequest request, Animal animal) {
        return AnimalExpense.builder()
                .expenseType(request.getExpenseType())
                .amount(request.getAmount())
                .expenseDate(request.getExpenseDate())
                .description(request.getDescription())
                .animal(animal)
                .build();
    }

    public void updateEntity(AnimalExpense expense, ExpenseRequest request) {
        expense.setExpenseType(request.getExpenseType());
        expense.setAmount(request.getAmount());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setDescription(request.getDescription());
    }

    public ExpenseResponse toResponse(AnimalExpense expense) {
        if (expense == null) {
            return null;
        }

        return ExpenseResponse.builder()
                .id(expense.getId())
                .animalId(expense.getAnimal().getId())
                .expenseType(expense.getExpenseType())
                .amount(expense.getAmount())
                .expenseDate(expense.getExpenseDate())
                .description(expense.getDescription())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }
}
