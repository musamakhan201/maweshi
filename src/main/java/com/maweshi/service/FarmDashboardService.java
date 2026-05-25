package com.maweshi.service;

import com.maweshi.dto.FarmDashboardResponse;
import com.maweshi.dto.VaccinationRecordResponse;
import com.maweshi.entity.AnimalTimeline;
import com.maweshi.entity.Farm;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.mapper.VaccinationRecordMapper;
import com.maweshi.repository.AnimalExpenseRepository;
import com.maweshi.repository.AnimalRepository;
import com.maweshi.repository.AnimalTimelineRepository;
import com.maweshi.repository.FarmRepository;
import com.maweshi.repository.VaccinationRecordRepository;
import com.maweshi.entity.VaccinationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FarmDashboardService {

    private static final int UPCOMING_VACCINATION_DAYS = 30;
    private static final int RECENT_TIMELINE_LIMIT = 10;

    private final FarmRepository farmRepository;
    private final AnimalRepository animalRepository;
    private final AnimalExpenseRepository expenseRepository;
    private final VaccinationRecordRepository vaccinationRecordRepository;
    private final AnimalTimelineRepository timelineRepository;
    private final VaccinationRecordMapper vaccinationRecordMapper;

    @Transactional(readOnly = true)
    public FarmDashboardResponse getFarmSummary(UUID ownerId, UUID farmId) {
        getOwnedFarm(ownerId, farmId);

        long totalAnimals = animalRepository.countByFarmIdAndOwnerId(farmId, ownerId);
        long pregnantAnimals = animalRepository.countPregnantByFarmIdAndOwnerId(farmId, ownerId);
        BigDecimal totalExpenses = expenseRepository.sumAmountByFarmIdAndOwnerId(farmId, ownerId);
        BigDecimal estimatedFarmValue = animalRepository.sumEstimatedValueByFarmIdAndOwnerId(farmId, ownerId);

        List<VaccinationRecordResponse> upcomingVaccinations = getUpcomingVaccinations(ownerId, farmId);
        List<FarmDashboardResponse.DashboardTimelineEvent> recentTimelineEvents = getRecentTimelineEvents(
                ownerId,
                farmId
        );

        return FarmDashboardResponse.builder()
                .farmId(farmId)
                .totalAnimals(totalAnimals)
                .pregnantAnimals(pregnantAnimals)
                .totalExpenses(totalExpenses)
                .estimatedFarmValue(estimatedFarmValue)
                .upcomingVaccinations(upcomingVaccinations)
                .recentTimelineEvents(recentTimelineEvents)
                .build();
    }

    private List<VaccinationRecordResponse> getUpcomingVaccinations(UUID ownerId, UUID farmId) {
        LocalDate today = LocalDate.now();
        LocalDate until = today.plusDays(UPCOMING_VACCINATION_DAYS);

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

    private List<FarmDashboardResponse.DashboardTimelineEvent> getRecentTimelineEvents(UUID ownerId, UUID farmId) {
        return timelineRepository.findRecentByFarmIdAndOwnerId(
                        farmId,
                        ownerId,
                        PageRequest.of(0, RECENT_TIMELINE_LIMIT)
                ).stream()
                .map(this::toDashboardTimelineEvent)
                .toList();
    }

    private FarmDashboardResponse.DashboardTimelineEvent toDashboardTimelineEvent(AnimalTimeline timeline) {
        return FarmDashboardResponse.DashboardTimelineEvent.builder()
                .id(timeline.getId())
                .animalId(timeline.getAnimal().getId())
                .animalName(timeline.getAnimal().getName())
                .animalTagNumber(timeline.getAnimal().getTagNumber())
                .eventType(timeline.getEventType().name())
                .title(timeline.getTitle())
                .description(timeline.getDescription())
                .eventDate(timeline.getEventDate())
                .referenceId(timeline.getReferenceId())
                .createdAt(timeline.getCreatedAt())
                .build();
    }

    private Farm getOwnedFarm(UUID ownerId, UUID farmId) {
        return farmRepository.findByIdAndOwnerId(farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Farm not found or access denied"));
    }
}
