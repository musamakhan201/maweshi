package com.maweshi.service;

import com.maweshi.dto.AnimalTimelineResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.AnimalExpense;
import com.maweshi.entity.AnimalTimeline;
import com.maweshi.entity.AnimalWeightRecord;
import com.maweshi.entity.PregnancyRecord;
import com.maweshi.entity.TimelineEventType;
import com.maweshi.entity.VaccinationRecord;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.mapper.AnimalTimelineMapper;
import com.maweshi.repository.AnimalRepository;
import com.maweshi.repository.AnimalTimelineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnimalTimelineService {

    private final AnimalTimelineRepository timelineRepository;
    private final AnimalRepository animalRepository;
    private final AnimalTimelineMapper timelineMapper;

    @Transactional(readOnly = true)
    public List<AnimalTimelineResponse> getTimeline(UUID ownerId, UUID farmId, UUID animalId) {
        getOwnedAnimal(ownerId, farmId, animalId);

        return timelineRepository.findByAnimalIdAndOwnerId(animalId, farmId, ownerId).stream()
                .map(timelineMapper::toResponse)
                .toList();
    }

    @Transactional
    public void recordAnimalCreated(Animal animal) {
        String displayName = resolveAnimalName(animal);
        saveEvent(
                animal,
                TimelineEventType.ANIMAL_CREATED,
                "Animal registered",
                "Animal " + displayName + " was added to the farm",
                resolveEventDate(animal.getPurchaseDate()),
                animal.getId()
        );
    }

    @Transactional
    public void recordExpenseAdded(Animal animal, AnimalExpense expense) {
        saveEvent(
                animal,
                TimelineEventType.EXPENSE_ADDED,
                "Expense recorded",
                expense.getExpenseType() + " expense of " + expense.getAmount() + ": " + expense.getDescription(),
                expense.getExpenseDate(),
                expense.getId()
        );
    }

    @Transactional
    public void recordWeightRecorded(Animal animal, AnimalWeightRecord record, boolean updated) {
        String action = updated ? "Weight updated" : "Weight recorded";
        saveEvent(
                animal,
                TimelineEventType.WEIGHT_RECORDED,
                action,
                "Weight recorded as " + record.getWeight() + " kg",
                record.getRecordedDate(),
                record.getId()
        );
    }

    @Transactional
    public void recordVaccinationAdded(Animal animal, VaccinationRecord record) {
        saveEvent(
                animal,
                TimelineEventType.VACCINATION,
                "Vaccination administered",
                record.getVaccineName() + " vaccination by " + defaultString(record.getDoctorName(), "unknown doctor"),
                record.getVaccinationDate(),
                record.getId()
        );
    }

    @Transactional
    public void recordPregnancyAdded(Animal animal, PregnancyRecord record) {
        saveEvent(
                animal,
                TimelineEventType.PREGNANCY,
                "Pregnancy recorded",
                "Pregnancy confirmed with expected delivery on " + record.getExpectedDeliveryDate(),
                record.getPregnancyDate(),
                record.getId()
        );
    }

    private void saveEvent(
            Animal animal,
            TimelineEventType eventType,
            String title,
            String description,
            LocalDate eventDate,
            UUID referenceId
    ) {
        AnimalTimeline timeline = AnimalTimeline.builder()
                .eventType(eventType)
                .title(title)
                .description(description)
                .eventDate(eventDate != null ? eventDate : LocalDate.now())
                .referenceId(referenceId)
                .animal(animal)
                .build();

        timelineRepository.save(timeline);
    }

    private Animal getOwnedAnimal(UUID ownerId, UUID farmId, UUID animalId) {
        return animalRepository.findByIdAndFarmIdAndOwnerId(animalId, farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Animal not found or access denied"));
    }

    private String resolveAnimalName(Animal animal) {
        if (animal.getName() != null && !animal.getName().isBlank()) {
            return animal.getName() + " (" + animal.getTagNumber() + ")";
        }
        return animal.getTagNumber();
    }

    private LocalDate resolveEventDate(LocalDate preferredDate) {
        return preferredDate != null ? preferredDate : LocalDate.now();
    }

    private String defaultString(String value, String fallback) {
        return value != null && !value.isBlank() ? value : fallback;
    }
}
