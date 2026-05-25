package com.maweshi.dto;

import com.maweshi.entity.AnimalGender;
import com.maweshi.entity.AnimalStatus;
import com.maweshi.entity.AnimalType;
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
public class AnimalRequest {

    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(max = 50)
    private String tagNumber;

    @NotNull
    private AnimalType animalType;

    @Size(max = 100)
    private String breed;

    @NotNull
    private AnimalGender gender;

    @PastOrPresent
    private LocalDate dateOfBirth;

    @PastOrPresent
    private LocalDate purchaseDate;

    @DecimalMin(value = "0.0", inclusive = false, message = "must be greater than zero")
    private BigDecimal purchasePrice;

    @DecimalMin(value = "0.0", inclusive = false, message = "must be greater than zero")
    private BigDecimal currentEstimatedValue;

    @DecimalMin(value = "0.0", inclusive = false, message = "must be greater than zero")
    private BigDecimal height;

    @DecimalMin(value = "0.0", inclusive = false, message = "must be greater than zero")
    private BigDecimal length;

    @DecimalMin(value = "0.0", inclusive = false, message = "must be greater than zero")
    private BigDecimal weight;

    @Size(max = 50)
    private String color;

    @Size(max = 500)
    private String imageUrl;

    @Size(max = 255)
    private String imagePublicId;

    @NotNull
    private AnimalStatus status;

    private Boolean isPregnant;
}
