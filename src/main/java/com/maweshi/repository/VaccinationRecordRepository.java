package com.maweshi.repository;

import com.maweshi.entity.VaccinationRecord;
import com.maweshi.entity.VaccinationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VaccinationRecordRepository extends JpaRepository<VaccinationRecord, UUID> {

    @Query("""
            SELECT v FROM VaccinationRecord v
            JOIN FETCH v.animal a
            JOIN a.farm f
            WHERE a.id = :animalId AND f.id = :farmId AND f.owner.id = :ownerId
            ORDER BY v.vaccinationDate DESC, v.createdAt DESC
            """)
    List<VaccinationRecord> findByAnimalIdAndOwnerId(
            @Param("animalId") UUID animalId,
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );

    @Query("""
            SELECT v FROM VaccinationRecord v
            JOIN FETCH v.animal a
            JOIN a.farm f
            WHERE v.id = :recordId AND a.id = :animalId AND f.id = :farmId AND f.owner.id = :ownerId
            """)
    Optional<VaccinationRecord> findByIdAndAnimalIdAndOwnerId(
            @Param("recordId") UUID recordId,
            @Param("animalId") UUID animalId,
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );

    @Query("""
            SELECT v FROM VaccinationRecord v
            JOIN FETCH v.animal a
            JOIN FETCH a.farm f
            WHERE f.id = :farmId AND f.owner.id = :ownerId
            AND v.nextDueDate IS NOT NULL
            AND v.nextDueDate >= :fromDate
            AND v.nextDueDate <= :toDate
            AND v.status <> :cancelledStatus
            ORDER BY v.nextDueDate ASC, a.tagNumber ASC
            """)
    List<VaccinationRecord> findUpcomingByFarmIdAndOwnerId(
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("cancelledStatus") VaccinationStatus cancelledStatus
    );
}
