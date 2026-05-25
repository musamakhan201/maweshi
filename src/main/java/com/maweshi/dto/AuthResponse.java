package com.maweshi.dto;

import com.maweshi.entity.AccountStatus;
import com.maweshi.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String token;
    private String type;
    private UUID userId;
    private String name;
    private String phoneNumber;
    private String email;
    private Role role;
    private AccountStatus accountStatus;
}
