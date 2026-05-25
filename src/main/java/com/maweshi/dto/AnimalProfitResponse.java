package com.maweshi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnimalProfitResponse {

    private UUID animalId;
    private String animalName;
    private String tagNumber;
    private UUID farmId;
    private BigDecimal currentEstimatedValue;
    private BigDecimal purchasePrice;
    private BigDecimal totalExpenses;
    private BigDecimal profit;
}
