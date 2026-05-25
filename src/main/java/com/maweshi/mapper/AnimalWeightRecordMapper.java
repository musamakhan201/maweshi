package com.maweshi.mapper;

import com.maweshi.dto.WeightRecordRequest;
import com.maweshi.dto.WeightRecordResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.AnimalWeightRecord;
import org.springframework.stereotype.Component;

@Component
public class AnimalWeightRecordMapper {

    public AnimalWeightRecord toEntity(WeightRecordRequest request, Animal animal) {
        return AnimalWeightRecord.builder()
                .weight(request.getWeight())
                .recordedDate(request.getRecordedDate())
                .notes(request.getNotes())
                .animal(animal)
                .build();
    }

    public void updateEntity(AnimalWeightRecord record, WeightRecordRequest request) {
        record.setWeight(request.getWeight());
        record.setRecordedDate(request.getRecordedDate());
        record.setNotes(request.getNotes());
    }

    public WeightRecordResponse toResponse(AnimalWeightRecord record) {
        if (record == null) {
            return null;
        }

        return WeightRecordResponse.builder()
                .id(record.getId())
                .animalId(record.getAnimal().getId())
                .weight(record.getWeight())
                .recordedDate(record.getRecordedDate())
                .notes(record.getNotes())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}
