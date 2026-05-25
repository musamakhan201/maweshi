package com.maweshi.dto;

import com.maweshi.entity.ExpenseType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseRequest {

    @NotNull
    private ExpenseType expenseType;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false, message = "must be greater than zero")
    private BigDecimal amount;

    @NotNull
    @PastOrPresent
    private LocalDate expenseDate;

    @NotBlank
    @Size(max = 255)
    private String description;
}
