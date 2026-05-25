package com.maweshi.dto;

import com.maweshi.entity.TimelineEventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnimalTimelineResponse {

    private UUID id;
    private UUID animalId;
    private TimelineEventType eventType;
    private String title;
    private String description;
    private LocalDate eventDate;
    private UUID referenceId;
    private Instant createdAt;
}
