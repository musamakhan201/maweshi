package com.maweshi.dto;

import com.maweshi.entity.PregnancyStatus;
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
public class PregnancyRecordRequest {

    @NotNull
    @PastOrPresent
    private LocalDate pregnancyDate;

    @PastOrPresent
    private LocalDate actualDeliveryDate;

    private PregnancyStatus status;

    @Size(max = 500)
    private String notes;
}
