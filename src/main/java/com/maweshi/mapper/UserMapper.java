package com.maweshi.mapper;

import com.maweshi.dto.AuthResponse;
import com.maweshi.dto.UserResponse;
import com.maweshi.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .phoneNumber(user.getPhoneNumber())
                .email(user.getEmail())
                .role(user.getRole())
                .accountStatus(user.getAccountStatus())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public AuthResponse toAuthResponse(User user, String token, String type) {
        if (user == null) {
            return null;
        }

        return AuthResponse.builder()
                .token(token)
                .type(type)
                .userId(user.getId())
                .name(user.getName())
                .phoneNumber(user.getPhoneNumber())
                .email(user.getEmail())
                .role(user.getRole())
                .accountStatus(user.getAccountStatus())
                .build();
    }
}
