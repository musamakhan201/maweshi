package com.maweshi.controller;

import com.maweshi.dto.AnimalTimelineResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.AnimalTimelineService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/farms/{farmId}/animals/{animalId}/timeline")
@RequiredArgsConstructor
@Tag(name = "Animal Timeline", description = "Animal event timeline APIs")
public class AnimalTimelineController {

    private final AnimalTimelineService timelineService;

    @GetMapping
    public ResponseEntity<List<AnimalTimelineResponse>> getTimeline(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID farmId,
            @PathVariable UUID animalId
    ) {
        return ResponseEntity.ok(timelineService.getTimeline(principal.getId(), farmId, animalId));
    }
}
