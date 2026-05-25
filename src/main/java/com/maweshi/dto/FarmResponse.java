package com.maweshi.dto;

import com.maweshi.entity.FarmType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmResponse {

    private UUID id;
    private String name;
    private String location;
    private String ownerName;
    private String phoneNumber;
    private String description;
    private FarmType farmType;
    private UUID ownerId;
    private Instant createdAt;
    private Instant updatedAt;
}
