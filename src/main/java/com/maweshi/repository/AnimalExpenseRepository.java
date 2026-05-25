package com.maweshi.repository;

import com.maweshi.entity.AnimalExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnimalExpenseRepository extends JpaRepository<AnimalExpense, UUID> {

    @Query("""
            SELECT e FROM AnimalExpense e
            JOIN FETCH e.animal a
            JOIN a.farm f
            WHERE a.id = :animalId AND f.id = :farmId AND f.owner.id = :ownerId
            ORDER BY e.expenseDate DESC, e.createdAt DESC
            """)
    List<AnimalExpense> findByAnimalIdAndOwnerId(
            @Param("animalId") UUID animalId,
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );

    @Query("""
            SELECT e FROM AnimalExpense e
            JOIN FETCH e.animal a
            JOIN a.farm f
            WHERE e.id = :expenseId AND a.id = :animalId AND f.id = :farmId AND f.owner.id = :ownerId
            """)
    Optional<AnimalExpense> findByIdAndAnimalIdAndOwnerId(
            @Param("expenseId") UUID expenseId,
            @Param("animalId") UUID animalId,
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );

    @Query("""
            SELECT COALESCE(SUM(e.amount), 0)
            FROM AnimalExpense e
            JOIN e.animal a
            JOIN a.farm f
            WHERE a.id = :animalId AND f.id = :farmId AND f.owner.id = :ownerId
            """)
    BigDecimal sumAmountByAnimalIdAndOwnerId(
            @Param("animalId") UUID animalId,
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );

    @Query("""
            SELECT COALESCE(SUM(e.amount), 0)
            FROM AnimalExpense e
            JOIN e.animal a
            JOIN a.farm f
            WHERE a.id = :animalId AND f.owner.id = :ownerId
            """)
    BigDecimal sumTotalExpensesByAnimalIdAndOwnerId(
            @Param("animalId") UUID animalId,
            @Param("ownerId") UUID ownerId
    );

    @Query("""
            SELECT COALESCE(SUM(e.amount), 0)
            FROM AnimalExpense e
            JOIN e.animal a
            JOIN a.farm f
            WHERE f.id = :farmId AND f.owner.id = :ownerId
            """)
    BigDecimal sumAmountByFarmIdAndOwnerId(
            @Param("farmId") UUID farmId,
            @Param("ownerId") UUID ownerId
    );
}
