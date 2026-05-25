package com.maweshi.mapper;

import com.maweshi.dto.VaccinationRecordRequest;
import com.maweshi.dto.VaccinationRecordResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.VaccinationRecord;
import com.maweshi.entity.VaccinationStatus;
import org.springframework.stereotype.Component;

@Component
public class VaccinationRecordMapper {

    public VaccinationRecord toEntity(VaccinationRecordRequest request, Animal animal) {
        return VaccinationRecord.builder()
                .vaccineName(request.getVaccineName())
                .vaccinationDate(request.getVaccinationDate())
                .nextDueDate(request.getNextDueDate())
                .doctorName(request.getDoctorName())
                .notes(request.getNotes())
                .status(resolveStatus(request))
                .animal(animal)
                .build();
    }

    public void updateEntity(VaccinationRecord record, VaccinationRecordRequest request) {
        record.setVaccineName(request.getVaccineName());
        record.setVaccinationDate(request.getVaccinationDate());
        record.setNextDueDate(request.getNextDueDate());
        record.setDoctorName(request.getDoctorName());
        record.setNotes(request.getNotes());
        record.setStatus(request.getStatus() != null ? request.getStatus() : record.getStatus());
    }

    public VaccinationRecordResponse toResponse(VaccinationRecord record) {
        if (record == null) {
            return null;
        }

        Animal animal = record.getAnimal();

        return VaccinationRecordResponse.builder()
                .id(record.getId())
                .animalId(animal.getId())
                .animalName(animal.getName())
                .animalTagNumber(animal.getTagNumber())
                .vaccineName(record.getVaccineName())
                .vaccinationDate(record.getVaccinationDate())
                .nextDueDate(record.getNextDueDate())
                .doctorName(record.getDoctorName())
                .notes(record.getNotes())
                .status(record.getStatus())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }

    private VaccinationStatus resolveStatus(VaccinationRecordRequest request) {
        if (request.getStatus() != null) {
            return request.getStatus();
        }

        if (request.getNextDueDate() != null && request.getNextDueDate().isAfter(request.getVaccinationDate())) {
            return VaccinationStatus.SCHEDULED;
        }

        return VaccinationStatus.COMPLETED;
    }
}
