package com.maweshi.dto;

import com.maweshi.entity.VaccinationStatus;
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
public class VaccinationRecordResponse {

    private UUID id;
    private UUID animalId;
    private String animalName;
    private String animalTagNumber;
    private String vaccineName;
    private LocalDate vaccinationDate;
    private LocalDate nextDueDate;
    private String doctorName;
    private String notes;
    private VaccinationStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
