package com.englishlearner.identity.auth.dto;

import java.time.LocalDateTime;

public record UserProfileResponse(
    String id,
    String username,
    String email,
    String role,
    LocalDateTime createdAt,
    LocalDateTime lastLoginAt
) {}
