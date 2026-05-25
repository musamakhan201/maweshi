package com.maweshi.mapper;

import com.maweshi.dto.AnimalTimelineResponse;
import com.maweshi.entity.AnimalTimeline;
import org.springframework.stereotype.Component;

@Component
public class AnimalTimelineMapper {

    public AnimalTimelineResponse toResponse(AnimalTimeline timeline) {
        if (timeline == null) {
            return null;
        }

        return AnimalTimelineResponse.builder()
                .id(timeline.getId())
                .animalId(timeline.getAnimal().getId())
                .eventType(timeline.getEventType())
                .title(timeline.getTitle())
                .description(timeline.getDescription())
                .eventDate(timeline.getEventDate())
                .referenceId(timeline.getReferenceId())
                .createdAt(timeline.getCreatedAt())
                .build();
    }
}
