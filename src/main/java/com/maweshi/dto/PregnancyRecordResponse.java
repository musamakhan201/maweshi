package com.maweshi.dto;

import com.maweshi.entity.PregnancyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PregnancyRecordResponse {

    private UUID id;
    private UUID animalId;
    private LocalDate pregnancyDate;
    private LocalDate expectedDeliveryDate;
    private LocalDate actualDeliveryDate;
    private PregnancyStatus status;
    private String notes;
    private Instant createdAt;
    private Instant updatedAt;
}
