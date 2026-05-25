package com.maweshi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmDashboardResponse {

    private UUID farmId;
    private long totalAnimals;
    private long pregnantAnimals;
    private BigDecimal totalExpenses;
    private BigDecimal estimatedFarmValue;
    private List<VaccinationRecordResponse> upcomingVaccinations;
    private List<DashboardTimelineEvent> recentTimelineEvents;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DashboardTimelineEvent {

        private UUID id;
        private UUID animalId;
        private String animalName;
        private String animalTagNumber;
        private String eventType;
        private String title;
        private String description;
        private LocalDate eventDate;
        private UUID referenceId;
        private Instant createdAt;
    }
}
