package com.maweshi.dto;

import com.maweshi.entity.AnimalGender;
import com.maweshi.entity.AnimalStatus;
import com.maweshi.entity.AnimalType;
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
public class AnimalResponse {

    private UUID id;
    private UUID farmId;
    private String name;
    private String tagNumber;
    private AnimalType animalType;
    private String breed;
    private AnimalGender gender;
    private LocalDate dateOfBirth;
    private LocalDate purchaseDate;
    private BigDecimal purchasePrice;
    private BigDecimal currentEstimatedValue;
    private BigDecimal height;
    private BigDecimal length;
    private BigDecimal weight;
    private String color;
    private String imageUrl;
    private String imagePublicId;
    private AnimalStatus status;
    private boolean isPregnant;
    private Instant createdAt;
    private Instant updatedAt;
}
