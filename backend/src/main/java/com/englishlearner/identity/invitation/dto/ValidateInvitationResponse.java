package com.englishlearner.identity.invitation.dto;

public record ValidateInvitationResponse(
    boolean valid,
    String code,
    Integer maxUses,
    Integer usedCount
) {}
