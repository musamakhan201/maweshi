package com.maweshi.repository;

import com.maweshi.entity.AnimalWeightRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnimalWeightRecordRepository extends JpaRepository<AnimalWeightRecord, UUID> {

    @Query("""
            SELECT w FROM AnimalWeightRecord w
            JOIN FETCH w.animal a
            JOIN a.farm f
            WHERE a.id = :animalId AND f.id = :farmId AND f.owner.id = :ownerId
            ORDER BY w.recordedDate ASC, w.createdAt ASC
            """)
    List<AnimalWeightRecord> findHistoryByAnimalIdAndOwnerId(
            @Param("animalId") UUID animalId,
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );

    @Query("""
            SELECT w FROM AnimalWeightRecord w
            JOIN FETCH w.animal a
            JOIN a.farm f
            WHERE w.id = :recordId AND a.id = :animalId AND f.id = :farmId AND f.owner.id = :ownerId
            """)
    Optional<AnimalWeightRecord> findByIdAndAnimalIdAndOwnerId(
            @Param("recordId") UUID recordId,
            @Param("animalId") UUID animalId,
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );
}
