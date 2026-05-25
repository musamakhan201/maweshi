package com.maweshi.dto;

import com.maweshi.entity.VaccinationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VaccinationRecordRequest {

    @NotBlank
    @Size(max = 100)
    private String vaccineName;

    @NotNull
    @PastOrPresent
    private LocalDate vaccinationDate;

    private LocalDate nextDueDate;

    @Size(max = 100)
    private String doctorName;

    @Size(max = 500)
    private String notes;

    private VaccinationStatus status;
}
