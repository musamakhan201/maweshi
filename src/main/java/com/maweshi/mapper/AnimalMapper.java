package com.maweshi.mapper;

import com.maweshi.dto.AnimalRequest;
import com.maweshi.dto.AnimalResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.AnimalStatus;
import com.maweshi.entity.Farm;
import org.springframework.stereotype.Component;

@Component
public class AnimalMapper {

    public Animal toEntity(AnimalRequest request, Farm farm) {
        return Animal.builder()
                .name(request.getName())
                .tagNumber(request.getTagNumber())
                .animalType(request.getAnimalType())
                .breed(request.getBreed())
                .gender(request.getGender())
                .dateOfBirth(request.getDateOfBirth())
                .purchaseDate(request.getPurchaseDate())
                .purchasePrice(request.getPurchasePrice())
                .currentEstimatedValue(request.getCurrentEstimatedValue())
                .height(request.getHeight())
                .length(request.getLength())
                .weight(request.getWeight())
                .color(request.getColor())
                .imageUrl(request.getImageUrl())
                .imagePublicId(request.getImagePublicId())
                .status(request.getStatus() != null ? request.getStatus() : AnimalStatus.ACTIVE)
                .pregnant(Boolean.TRUE.equals(request.getIsPregnant()))
                .farm(farm)
                .build();
    }

    public void updateEntity(Animal animal, AnimalRequest request) {
        animal.setName(request.getName());
        animal.setTagNumber(request.getTagNumber());
        animal.setAnimalType(request.getAnimalType());
        animal.setBreed(request.getBreed());
        animal.setGender(request.getGender());
        animal.setDateOfBirth(request.getDateOfBirth());
        animal.setPurchaseDate(request.getPurchaseDate());
        animal.setPurchasePrice(request.getPurchasePrice());
        animal.setCurrentEstimatedValue(request.getCurrentEstimatedValue());
        animal.setHeight(request.getHeight());
        animal.setLength(request.getLength());
        animal.setWeight(request.getWeight());
        animal.setColor(request.getColor());
        animal.setImageUrl(request.getImageUrl());
        animal.setImagePublicId(request.getImagePublicId());
        animal.setStatus(request.getStatus());
        animal.setPregnant(Boolean.TRUE.equals(request.getIsPregnant()));
    }

    public AnimalResponse toResponse(Animal animal) {
        if (animal == null) {
            return null;
        }

        return AnimalResponse.builder()
                .id(animal.getId())
                .farmId(animal.getFarm().getId())
                .name(animal.getName())
                .tagNumber(animal.getTagNumber())
                .animalType(animal.getAnimalType())
                .breed(animal.getBreed())
                .gender(animal.getGender())
                .dateOfBirth(animal.getDateOfBirth())
                .purchaseDate(animal.getPurchaseDate())
                .purchasePrice(animal.getPurchasePrice())
                .currentEstimatedValue(animal.getCurrentEstimatedValue())
                .height(animal.getHeight())
                .length(animal.getLength())
                .weight(animal.getWeight())
                .color(animal.getColor())
                .imageUrl(animal.getImageUrl())
                .imagePublicId(animal.getImagePublicId())
                .status(animal.getStatus())
                .isPregnant(animal.isPregnant())
                .createdAt(animal.getCreatedAt())
                .updatedAt(animal.getUpdatedAt())
                .build();
    }
}
