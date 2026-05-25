package com.maweshi.service;

import com.maweshi.dto.PregnancyRecordRequest;
import com.maweshi.dto.PregnancyRecordResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.AnimalGender;
import com.maweshi.entity.PregnancyRecord;
import com.maweshi.entity.PregnancyStatus;
import com.maweshi.exception.BadRequestException;
import com.maweshi.exception.ConflictException;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.mapper.PregnancyRecordMapper;
import com.maweshi.repository.AnimalRepository;
import com.maweshi.repository.PregnancyRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PregnancyRecordService {

    private static final EnumSet<PregnancyStatus> ACTIVE_STATUSES =
            EnumSet.of(PregnancyStatus.CONFIRMED, PregnancyStatus.IN_PROGRESS);

    private final PregnancyRecordRepository pregnancyRecordRepository;
    private final AnimalRepository animalRepository;
    private final PregnancyRecordMapper pregnancyRecordMapper;
    private final PregnancyDeliveryCalculator deliveryCalculator;
    private final AnimalTimelineService timelineService;

    @Transactional
    public PregnancyRecordResponse create(UUID ownerId, UUID farmId, UUID animalId, PregnancyRecordRequest request) {
        Animal animal = getOwnedAnimal(ownerId, farmId, animalId);
        validateFemaleAnimal(animal);
        validatePregnancyRequest(request);

        if (pregnancyRecordRepository.existsByAnimalIdAndStatusIn(animalId, ACTIVE_STATUSES)) {
            throw new ConflictException("Animal already has an active pregnancy record");
        }

        PregnancyStatus status = request.getStatus() != null ? request.getStatus() : PregnancyStatus.CONFIRMED;
        LocalDate expectedDeliveryDate = deliveryCalculator.calculateExpectedDeliveryDate(
                request.getPregnancyDate(),
                animal.getAnimalType()
        );

        PregnancyRecord record = pregnancyRecordMapper.toEntity(request, animal, expectedDeliveryDate);
        record.setStatus(status);
        PregnancyRecord saved = pregnancyRecordRepository.save(record);

        syncAnimalPregnancyFlag(animal);
        timelineService.recordPregnancyAdded(animal, saved);

        return pregnancyRecordMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PregnancyRecordResponse> getAll(UUID ownerId, UUID farmId, UUID animalId) {
        getOwnedAnimal(ownerId, farmId, animalId);

        return pregnancyRecordRepository.findByAnimalIdAndOwnerId(animalId, farmId, ownerId).stream()
                .map(pregnancyRecordMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PregnancyRecordResponse getById(UUID ownerId, UUID farmId, UUID animalId, UUID recordId) {
        PregnancyRecord record = getOwnedRecord(ownerId, farmId, animalId, recordId);
        return pregnancyRecordMapper.toResponse(record);
    }

    @Transactional
    public PregnancyRecordResponse update(
            UUID ownerId,
            UUID farmId,
            UUID animalId,
            UUID recordId,
            PregnancyRecordRequest request
    ) {
        Animal animal = getOwnedAnimal(ownerId, farmId, animalId);
        validateFemaleAnimal(animal);
        validatePregnancyRequest(request);

        PregnancyRecord record = getOwnedRecord(ownerId, farmId, animalId, recordId);

        PregnancyStatus newStatus = request.getStatus() != null ? request.getStatus() : record.getStatus();
        if (ACTIVE_STATUSES.contains(newStatus)
                && pregnancyRecordRepository.existsByAnimalIdAndStatusInAndIdNot(animalId, ACTIVE_STATUSES, recordId)) {
            throw new ConflictException("Animal already has another active pregnancy record");
        }

        LocalDate expectedDeliveryDate = deliveryCalculator.calculateExpectedDeliveryDate(
                request.getPregnancyDate(),
                animal.getAnimalType()
        );

        pregnancyRecordMapper.updateEntity(record, request, expectedDeliveryDate);
        record.setStatus(newStatus);

        syncAnimalPregnancyFlag(animal);

        return pregnancyRecordMapper.toResponse(record);
    }

    @Transactional
    public void delete(UUID ownerId, UUID farmId, UUID animalId, UUID recordId) {
        Animal animal = getOwnedAnimal(ownerId, farmId, animalId);
        PregnancyRecord record = getOwnedRecord(ownerId, farmId, animalId, recordId);
        pregnancyRecordRepository.delete(record);
        syncAnimalPregnancyFlag(animal);
    }

    private Animal getOwnedAnimal(UUID ownerId, UUID farmId, UUID animalId) {
        return animalRepository.findByIdAndFarmIdAndOwnerId(animalId, farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Animal not found or access denied"));
    }

    private PregnancyRecord getOwnedRecord(UUID ownerId, UUID farmId, UUID animalId, UUID recordId) {
        return pregnancyRecordRepository.findByIdAndAnimalIdAndOwnerId(recordId, animalId, farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Pregnancy record not found or access denied"));
    }

    private void validateFemaleAnimal(Animal animal) {
        if (animal.getGender() != AnimalGender.FEMALE) {
            throw new BadRequestException("Pregnancy records can only be created for female animals");
        }
    }

    private void validatePregnancyRequest(PregnancyRecordRequest request) {
        if (request.getActualDeliveryDate() != null
                && request.getActualDeliveryDate().isBefore(request.getPregnancyDate())) {
            throw new BadRequestException("Actual delivery date cannot be before pregnancy date");
        }

        if (request.getStatus() == PregnancyStatus.COMPLETED && request.getActualDeliveryDate() == null) {
            throw new BadRequestException("Actual delivery date is required when status is COMPLETED");
        }
    }

    private void syncAnimalPregnancyFlag(Animal animal) {
        boolean hasActivePregnancy = pregnancyRecordRepository.existsByAnimalIdAndStatusIn(
                animal.getId(),
                ACTIVE_STATUSES
        );
        animal.setPregnant(hasActivePregnancy);
    }
}
