package com.maweshi.dto;

import com.maweshi.entity.AccountStatus;
import com.maweshi.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private UUID id;
    private String name;
    private String phoneNumber;
    private String email;
    private Role role;
    private AccountStatus accountStatus;
    private Instant createdAt;
}
