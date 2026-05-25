package com.maweshi.service;

import com.maweshi.dto.FarmRequest;
import com.maweshi.dto.FarmResponse;
import com.maweshi.entity.Farm;
import com.maweshi.entity.User;
import com.maweshi.exception.ConflictException;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.exception.ResourceNotFoundException;
import com.maweshi.mapper.FarmMapper;
import com.maweshi.repository.FarmRepository;
import com.maweshi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FarmService {

    private final FarmRepository farmRepository;
    private final UserRepository userRepository;
    private final FarmMapper farmMapper;

    @Transactional
    public FarmResponse create(UUID ownerId, FarmRequest request) {
        User owner = getOwner(ownerId);

        if (farmRepository.existsByNameAndOwnerId(request.getName(), ownerId)) {
            throw new ConflictException("You already have a farm with this name");
        }

        Farm farm = farmMapper.toEntity(request, owner);
        return farmMapper.toResponse(farmRepository.save(farm));
    }

    @Transactional(readOnly = true)
    public List<FarmResponse> getAllByOwner(UUID ownerId) {
        return farmRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(farmMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FarmResponse getById(UUID ownerId, UUID farmId) {
        Farm farm = getOwnedFarm(ownerId, farmId);
        return farmMapper.toResponse(farm);
    }

    @Transactional
    public FarmResponse update(UUID ownerId, UUID farmId, FarmRequest request) {
        Farm farm = getOwnedFarm(ownerId, farmId);

        if (farmRepository.existsByNameAndOwnerIdAndIdNot(request.getName(), ownerId, farmId)) {
            throw new ConflictException("You already have a farm with this name");
        }

        farmMapper.updateEntity(farm, request);
        return farmMapper.toResponse(farm);
    }

    @Transactional
    public void delete(UUID ownerId, UUID farmId) {
        Farm farm = getOwnedFarm(ownerId, farmId);
        farmRepository.delete(farm);
    }

    private User getOwner(UUID ownerId) {
        return userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + ownerId));
    }

    private Farm getOwnedFarm(UUID ownerId, UUID farmId) {
        return farmRepository.findByIdAndOwnerId(farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Farm not found or access denied"));
    }
}
