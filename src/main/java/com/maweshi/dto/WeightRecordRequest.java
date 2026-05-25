package com.maweshi.dto;

import jakarta.validation.constraints.DecimalMin;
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
public class WeightRecordRequest {

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false, message = "must be greater than zero")
    private BigDecimal weight;

    @NotNull
    @PastOrPresent
    private LocalDate recordedDate;

    @Size(max = 500)
    private String notes;
}
