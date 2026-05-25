package com.maweshi.service;

import com.maweshi.dto.AnimalRequest;
import com.maweshi.dto.AnimalResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.AnimalGender;
import com.maweshi.entity.AnimalStatus;
import com.maweshi.entity.Farm;
import com.maweshi.exception.BadRequestException;
import com.maweshi.exception.ConflictException;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.mapper.AnimalMapper;
import com.maweshi.repository.AnimalRepository;
import com.maweshi.repository.FarmRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnimalService {

    private final AnimalRepository animalRepository;
    private final FarmRepository farmRepository;
    private final AnimalMapper animalMapper;
    private final AnimalTimelineService timelineService;
    private final SubscriptionService subscriptionService;
    private final ImageUploadService imageUploadService;

    @Transactional
    public AnimalResponse create(UUID ownerId, UUID farmId, AnimalRequest request) {
        Farm farm = getOwnedFarm(ownerId, farmId);
        validateAnimalRequest(request);

        if (willBeActive(request)) {
            subscriptionService.assertCanAddActiveAnimal(ownerId);
        }

        if (animalRepository.existsByTagNumberAndFarmId(request.getTagNumber(), farmId)) {
            throw new ConflictException("An animal with this tag number already exists in the farm");
        }

        Animal animal = animalMapper.toEntity(request, farm);
        Animal saved = animalRepository.save(animal);
        timelineService.recordAnimalCreated(saved);
        return animalMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AnimalResponse> getAllByFarm(UUID ownerId, UUID farmId) {
        getOwnedFarm(ownerId, farmId);

        return animalRepository.findByFarmIdAndOwnerId(farmId, ownerId).stream()
                .map(animalMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AnimalResponse getById(UUID ownerId, UUID farmId, UUID animalId) {
        Animal animal = getOwnedAnimal(ownerId, farmId, animalId);
        return animalMapper.toResponse(animal);
    }

    @Transactional
    public AnimalResponse update(UUID ownerId, UUID farmId, UUID animalId, AnimalRequest request) {
        Animal animal = getOwnedAnimal(ownerId, farmId, animalId);
        validateAnimalRequest(request);

        if (animalRepository.existsByTagNumberAndFarmIdAndIdNot(request.getTagNumber(), farmId, animalId)) {
            throw new ConflictException("An animal with this tag number already exists in the farm");
        }

        String previousPublicId = animal.getImagePublicId();
        animalMapper.updateEntity(animal, request);
        handleImageChange(previousPublicId, request.getImagePublicId());

        return animalMapper.toResponse(animal);
    }

    @Transactional
    public void delete(UUID ownerId, UUID farmId, UUID animalId) {
        Animal animal = getOwnedAnimal(ownerId, farmId, animalId);
        imageUploadService.deleteImageSafely(animal.getImagePublicId());
        animalRepository.delete(animal);
    }

    private void handleImageChange(String previousPublicId, String newPublicId) {
        if (Objects.equals(previousPublicId, newPublicId)) {
            return;
        }

        if (StringUtils.hasText(previousPublicId)) {
            imageUploadService.deleteImageSafely(previousPublicId);
        }
    }

    private Farm getOwnedFarm(UUID ownerId, UUID farmId) {
        return farmRepository.findByIdAndOwnerId(farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Farm not found or access denied"));
    }

    private Animal getOwnedAnimal(UUID ownerId, UUID farmId, UUID animalId) {
        return animalRepository.findByIdAndFarmIdAndOwnerId(animalId, farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Animal not found or access denied"));
    }

    private void validateAnimalRequest(AnimalRequest request) {
        if (Boolean.TRUE.equals(request.getIsPregnant()) && request.getGender() != AnimalGender.FEMALE) {
            throw new BadRequestException("Only female animals can be marked as pregnant");
        }

        if (request.getDateOfBirth() != null
                && request.getPurchaseDate() != null
                && request.getPurchaseDate().isBefore(request.getDateOfBirth())) {
            throw new BadRequestException("Purchase date cannot be before date of birth");
        }
    }

    private boolean willBeActive(AnimalRequest request) {
        return request.getStatus() == null || request.getStatus() == AnimalStatus.ACTIVE;
    }
}
