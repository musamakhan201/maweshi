package com.maweshi.mapper;

import com.maweshi.dto.PregnancyRecordRequest;
import com.maweshi.dto.PregnancyRecordResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.PregnancyRecord;
import com.maweshi.entity.PregnancyStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class PregnancyRecordMapper {

    public PregnancyRecord toEntity(
            PregnancyRecordRequest request,
            Animal animal,
            LocalDate expectedDeliveryDate
    ) {
        return PregnancyRecord.builder()
                .pregnancyDate(request.getPregnancyDate())
                .expectedDeliveryDate(expectedDeliveryDate)
                .actualDeliveryDate(request.getActualDeliveryDate())
                .status(request.getStatus() != null ? request.getStatus() : PregnancyStatus.CONFIRMED)
                .notes(request.getNotes())
                .animal(animal)
                .build();
    }

    public void updateEntity(
            PregnancyRecord record,
            PregnancyRecordRequest request,
            LocalDate expectedDeliveryDate
    ) {
        record.setPregnancyDate(request.getPregnancyDate());
        record.setExpectedDeliveryDate(expectedDeliveryDate);
        record.setActualDeliveryDate(request.getActualDeliveryDate());
        if (request.getStatus() != null) {
            record.setStatus(request.getStatus());
        }
        record.setNotes(request.getNotes());
    }

    public PregnancyRecordResponse toResponse(PregnancyRecord record) {
        if (record == null) {
            return null;
        }

        return PregnancyRecordResponse.builder()
                .id(record.getId())
                .animalId(record.getAnimal().getId())
                .pregnancyDate(record.getPregnancyDate())
                .expectedDeliveryDate(record.getExpectedDeliveryDate())
                .actualDeliveryDate(record.getActualDeliveryDate())
                .status(record.getStatus())
                .notes(record.getNotes())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}
