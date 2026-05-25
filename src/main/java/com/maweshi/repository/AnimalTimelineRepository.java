package com.maweshi.repository;

import com.maweshi.entity.AnimalTimeline;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AnimalTimelineRepository extends JpaRepository<AnimalTimeline, UUID> {

    @Query("""
            SELECT t FROM AnimalTimeline t
            JOIN FETCH t.animal a
            JOIN a.farm f
            WHERE a.id = :animalId AND f.id = :farmId AND f.owner.id = :ownerId
            ORDER BY t.eventDate DESC, t.createdAt DESC
            """)
    List<AnimalTimeline> findByAnimalIdAndOwnerId(
            @Param("animalId") UUID animalId,
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );

    @Query("""
            SELECT t FROM AnimalTimeline t
            JOIN FETCH t.animal a
            JOIN a.farm f
            WHERE f.id = :farmId AND f.owner.id = :ownerId
            ORDER BY t.eventDate DESC, t.createdAt DESC
            """)
    List<AnimalTimeline> findRecentByFarmIdAndOwnerId(
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId,
            Pageable pageable
    );
}
