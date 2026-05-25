package com.maweshi.service;

import com.maweshi.dto.VaccinationRecordRequest;
import com.maweshi.dto.VaccinationRecordResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.Farm;
import com.maweshi.entity.VaccinationRecord;
import com.maweshi.entity.VaccinationStatus;
import com.maweshi.exception.BadRequestException;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.mapper.VaccinationRecordMapper;
import com.maweshi.repository.AnimalRepository;
import com.maweshi.repository.FarmRepository;
import com.maweshi.repository.VaccinationRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VaccinationRecordService {

    private static final int UPCOMING_WINDOW_DAYS = 30;

    private final VaccinationRecordRepository vaccinationRecordRepository;
    private final AnimalRepository animalRepository;
    private final FarmRepository farmRepository;
    private final VaccinationRecordMapper vaccinationRecordMapper;
    private final AnimalTimelineService timelineService;

    @Transactional
    public VaccinationRecordResponse create(
            UUID ownerId,
            UUID farmId,
            UUID animalId,
            VaccinationRecordRequest request
    ) {
        Animal animal = getOwnedAnimal(ownerId, farmId, animalId);
        validateRequest(request);

        VaccinationRecord record = vaccinationRecordMapper.toEntity(request, animal);
        VaccinationRecord saved = vaccinationRecordRepository.save(record);
        timelineService.recordVaccinationAdded(animal, saved);
        return vaccinationRecordMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VaccinationRecordResponse> getAll(UUID ownerId, UUID farmId, UUID animalId) {
        getOwnedAnimal(ownerId, farmId, animalId);

        return vaccinationRecordRepository.findByAnimalIdAndOwnerId(animalId, farmId, ownerId).stream()
                .map(vaccinationRecordMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VaccinationRecordResponse getById(UUID ownerId, UUID farmId, UUID animalId, UUID recordId) {
        VaccinationRecord record = getOwnedRecord(ownerId, farmId, animalId, recordId);
        return vaccinationRecordMapper.toResponse(record);
    }

    @Transactional
    public VaccinationRecordResponse update(
            UUID ownerId,
            UUID farmId,
            UUID animalId,
            UUID recordId,
            VaccinationRecordRequest request
    ) {
        VaccinationRecord record = getOwnedRecord(ownerId, farmId, animalId, recordId);
        validateRequest(request);
        vaccinationRecordMapper.updateEntity(record, request);
        return vaccinationRecordMapper.toResponse(record);
    }

    @Transactional
    public void delete(UUID ownerId, UUID farmId, UUID animalId, UUID recordId) {
        VaccinationRecord record = getOwnedRecord(ownerId, farmId, animalId, recordId);
        vaccinationRecordRepository.delete(record);
    }

    @Transactional(readOnly = true)
    public List<VaccinationRecordResponse> getUpcoming(UUID ownerId, UUID farmId) {
        getOwnedFarm(ownerId, farmId);

        LocalDate today = LocalDate.now();
        LocalDate until = today.plusDays(UPCOMING_WINDOW_DAYS);

        return vaccinationRecordRepository.findUpcomingByFarmIdAndOwnerId(
                        farmId,
                        ownerId,
                        today,
                        until,
                        VaccinationStatus.CANCELLED
                ).stream()
                .map(vaccinationRecordMapper::toResponse)
                .toList();
    }

    private Farm getOwnedFarm(UUID ownerId, UUID farmId) {
        return farmRepository.findByIdAndOwnerId(farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Farm not found or access denied"));
    }

    private Animal getOwnedAnimal(UUID ownerId, UUID farmId, UUID animalId) {
        return animalRepository.findByIdAndFarmIdAndOwnerId(animalId, farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Animal not found or access denied"));
    }

    private VaccinationRecord getOwnedRecord(UUID ownerId, UUID farmId, UUID animalId, UUID recordId) {
        return vaccinationRecordRepository.findByIdAndAnimalIdAndOwnerId(recordId, animalId, farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Vaccination record not found or access denied"));
    }

    private void validateRequest(VaccinationRecordRequest request) {
        if (request.getNextDueDate() != null && request.getNextDueDate().isBefore(request.getVaccinationDate())) {
            throw new BadRequestException("Next due date cannot be before vaccination date");
        }
    }
}
