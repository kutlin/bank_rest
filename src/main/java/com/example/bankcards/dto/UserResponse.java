package com.example.bankcards.dto;

import com.example.bankcards.entity.UserRole;
import com.example.bankcards.entity.UserStatus;

public record UserResponse(
        Long id,
        String username,
        UserRole role,
        UserStatus status
) {}
