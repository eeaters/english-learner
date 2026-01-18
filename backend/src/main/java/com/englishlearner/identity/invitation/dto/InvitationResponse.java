package com.englishlearner.identity.invitation.dto;

import java.time.LocalDateTime;

public record InvitationResponse(
    String id,
    String code,
    int maxUses,
    int usedCount,
    LocalDateTime expiresAt,
    LocalDateTime createdAt
) {}
