package com.maweshi.service;

import com.maweshi.dto.WeightRecordRequest;
import com.maweshi.dto.WeightRecordResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.AnimalWeightRecord;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.mapper.AnimalWeightRecordMapper;
import com.maweshi.repository.AnimalRepository;
import com.maweshi.repository.AnimalWeightRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnimalWeightRecordService {

    private final AnimalWeightRecordRepository weightRecordRepository;
    private final AnimalRepository animalRepository;
    private final AnimalWeightRecordMapper weightRecordMapper;
    private final AnimalTimelineService timelineService;

    @Transactional
    public WeightRecordResponse create(UUID ownerId, UUID farmId, UUID animalId, WeightRecordRequest request) {
        Animal animal = getOwnedAnimal(ownerId, farmId, animalId);
        AnimalWeightRecord record = weightRecordMapper.toEntity(request, animal);
        AnimalWeightRecord saved = weightRecordRepository.save(record);
        timelineService.recordWeightRecorded(animal, saved, false);
        return weightRecordMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<WeightRecordResponse> getHistory(UUID ownerId, UUID farmId, UUID animalId) {
        getOwnedAnimal(ownerId, farmId, animalId);

        return weightRecordRepository.findHistoryByAnimalIdAndOwnerId(animalId, farmId, ownerId).stream()
                .map(weightRecordMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public WeightRecordResponse getById(UUID ownerId, UUID farmId, UUID animalId, UUID recordId) {
        AnimalWeightRecord record = getOwnedRecord(ownerId, farmId, animalId, recordId);
        return weightRecordMapper.toResponse(record);
    }

    @Transactional
    public WeightRecordResponse update(
            UUID ownerId,
            UUID farmId,
            UUID animalId,
            UUID recordId,
            WeightRecordRequest request
    ) {
        AnimalWeightRecord record = getOwnedRecord(ownerId, farmId, animalId, recordId);
        weightRecordMapper.updateEntity(record, request);
        timelineService.recordWeightRecorded(record.getAnimal(), record, true);
        return weightRecordMapper.toResponse(record);
    }

    @Transactional
    public void delete(UUID ownerId, UUID farmId, UUID animalId, UUID recordId) {
        AnimalWeightRecord record = getOwnedRecord(ownerId, farmId, animalId, recordId);
        weightRecordRepository.delete(record);
    }

    private Animal getOwnedAnimal(UUID ownerId, UUID farmId, UUID animalId) {
        return animalRepository.findByIdAndFarmIdAndOwnerId(animalId, farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Animal not found or access denied"));
    }

    private AnimalWeightRecord getOwnedRecord(UUID ownerId, UUID farmId, UUID animalId, UUID recordId) {
        return weightRecordRepository.findByIdAndAnimalIdAndOwnerId(recordId, animalId, farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Weight record not found or access denied"));
    }
}
