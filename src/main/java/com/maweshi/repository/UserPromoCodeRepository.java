package com.maweshi.repository;

import com.maweshi.entity.UserPromoCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserPromoCodeRepository extends JpaRepository<UserPromoCode, UUID> {

    boolean existsByUserIdAndPromoCodeId(UUID userId, UUID promoCodeId);
}
