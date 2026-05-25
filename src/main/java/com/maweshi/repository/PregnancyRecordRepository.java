package com.maweshi.repository;

import com.maweshi.entity.PregnancyRecord;
import com.maweshi.entity.PregnancyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PregnancyRecordRepository extends JpaRepository<PregnancyRecord, UUID> {

    @Query("""
            SELECT p FROM PregnancyRecord p
            JOIN FETCH p.animal a
            JOIN a.farm f
            WHERE a.id = :animalId AND f.id = :farmId AND f.owner.id = :ownerId
            ORDER BY p.pregnancyDate DESC, p.createdAt DESC
            """)
    List<PregnancyRecord> findByAnimalIdAndOwnerId(
            @Param("animalId") UUID animalId,
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );

    @Query("""
            SELECT p FROM PregnancyRecord p
            JOIN FETCH p.animal a
            JOIN a.farm f
            WHERE p.id = :recordId AND a.id = :animalId AND f.id = :farmId AND f.owner.id = :ownerId
            """)
    Optional<PregnancyRecord> findByIdAndAnimalIdAndOwnerId(
            @Param("recordId") UUID recordId,
            @Param("animalId") UUID animalId,
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );

    boolean existsByAnimalIdAndStatusIn(UUID animalId, Collection<PregnancyStatus> statuses);

    boolean existsByAnimalIdAndStatusInAndIdNot(UUID animalId, Collection<PregnancyStatus> statuses, UUID id);
}
