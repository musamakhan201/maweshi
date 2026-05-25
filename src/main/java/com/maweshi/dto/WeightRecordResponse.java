package com.maweshi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeightRecordResponse {

    private UUID id;
    private UUID animalId;
    private BigDecimal weight;
    private LocalDate recordedDate;
    private String notes;
    private Instant createdAt;
    private Instant updatedAt;
}
