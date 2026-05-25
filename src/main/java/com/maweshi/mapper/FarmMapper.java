package com.maweshi.mapper;

import com.maweshi.dto.FarmRequest;
import com.maweshi.dto.FarmResponse;
import com.maweshi.entity.Farm;
import com.maweshi.entity.User;
import org.springframework.stereotype.Component;

@Component
public class FarmMapper {

    public Farm toEntity(FarmRequest request, User owner) {
        return Farm.builder()
                .name(request.getName())
                .location(request.getLocation())
                .ownerName(request.getOwnerName())
                .phoneNumber(request.getPhoneNumber())
                .description(request.getDescription())
                .farmType(request.getFarmType())
                .owner(owner)
                .build();
    }

    public void updateEntity(Farm farm, FarmRequest request) {
        farm.setName(request.getName());
        farm.setLocation(request.getLocation());
        farm.setOwnerName(request.getOwnerName());
        farm.setPhoneNumber(request.getPhoneNumber());
        farm.setDescription(request.getDescription());
        farm.setFarmType(request.getFarmType());
    }

    public FarmResponse toResponse(Farm farm) {
        if (farm == null) {
            return null;
        }

        return FarmResponse.builder()
                .id(farm.getId())
                .name(farm.getName())
                .location(farm.getLocation())
                .ownerName(farm.getOwnerName())
                .phoneNumber(farm.getPhoneNumber())
                .description(farm.getDescription())
                .farmType(farm.getFarmType())
                .ownerId(farm.getOwner().getId())
                .createdAt(farm.getCreatedAt())
                .updatedAt(farm.getUpdatedAt())
                .build();
    }
}
