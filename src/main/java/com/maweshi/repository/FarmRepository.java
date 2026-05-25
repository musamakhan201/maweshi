package com.maweshi.repository;

import com.maweshi.entity.Farm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FarmRepository extends JpaRepository<Farm, UUID> {

    @Query("SELECT f FROM Farm f JOIN FETCH f.owner WHERE f.owner.id = :ownerId ORDER BY f.createdAt DESC")
    List<Farm> findByOwnerIdOrderByCreatedAtDesc(@Param("ownerId") UUID ownerId);

    @Query("SELECT f FROM Farm f JOIN FETCH f.owner WHERE f.id = :id AND f.owner.id = :ownerId")
    Optional<Farm> findByIdAndOwnerId(@Param("id") UUID id, @Param("ownerId") UUID ownerId);

    boolean existsByNameAndOwnerId(String name, UUID ownerId);

    boolean existsByNameAndOwnerIdAndIdNot(String name, UUID ownerId, UUID id);
}
