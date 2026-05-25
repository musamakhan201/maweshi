package com.maweshi.repository;

import com.maweshi.entity.AiDailyUsage;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface AiDailyUsageRepository extends JpaRepository<AiDailyUsage, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT u FROM AiDailyUsage u
            JOIN FETCH u.user
            WHERE u.user.id = :userId AND u.usageDate = :usageDate
            """)
    Optional<AiDailyUsage> findByUserIdAndUsageDateForUpdate(
            @Param("userId") UUID userId,
            @Param("usageDate") LocalDate usageDate
    );
}
