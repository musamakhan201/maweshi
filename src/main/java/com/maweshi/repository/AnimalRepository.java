package com.maweshi.repository;

import com.maweshi.entity.Animal;
import com.maweshi.entity.AnimalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnimalRepository extends JpaRepository<Animal, UUID> {

    @Query("SELECT a FROM Animal a JOIN FETCH a.farm f JOIN FETCH f.owner WHERE f.id = :farmId AND f.owner.id = :ownerId ORDER BY a.createdAt DESC")
    List<Animal> findByFarmIdAndOwnerId(@Param("farmId") UUID farmId, @Param("ownerId") UUID ownerId);

    @Query("SELECT a FROM Animal a JOIN FETCH a.farm f JOIN FETCH f.owner WHERE a.id = :animalId AND f.id = :farmId AND f.owner.id = :ownerId")
    Optional<Animal> findByIdAndFarmIdAndOwnerId(
            @Param("animalId") UUID animalId,
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );

    @Query("SELECT a FROM Animal a JOIN FETCH a.farm f JOIN FETCH f.owner WHERE a.id = :animalId AND f.owner.id = :ownerId")
    Optional<Animal> findByIdAndOwnerId(@Param("animalId") UUID animalId, @Param("ownerId") UUID ownerId);

    boolean existsByTagNumberAndFarmId(String tagNumber, UUID farmId);

    boolean existsByTagNumberAndFarmIdAndIdNot(String tagNumber, UUID farmId, UUID id);

    @Query("SELECT COUNT(a) FROM Animal a JOIN a.farm f WHERE f.id = :farmId AND f.owner.id = :ownerId")
    long countByFarmIdAndOwnerId(@Param("farmId") UUID farmId, @Param("ownerId") UUID ownerId);

    @Query("""
            SELECT COUNT(a)
            FROM Animal a
            JOIN a.farm f
            WHERE f.owner.id = :ownerId AND a.status = :status
            """)
    long countActiveByOwnerId(@Param("ownerId") UUID ownerId, @Param("status") AnimalStatus status);

    @Query("SELECT COUNT(a) FROM Animal a JOIN a.farm f WHERE f.id = :farmId AND f.owner.id = :ownerId AND a.pregnant = true")
    long countPregnantByFarmIdAndOwnerId(@Param("farmId") UUID farmId, @Param("ownerId") UUID ownerId);

    @Query("""
            SELECT COALESCE(SUM(a.currentEstimatedValue), 0)
            FROM Animal a
            JOIN a.farm f
            WHERE f.id = :farmId AND f.owner.id = :ownerId
            """)
    java.math.BigDecimal sumEstimatedValueByFarmIdAndOwnerId(
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );
}
