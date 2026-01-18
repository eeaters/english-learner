package com.englishlearner.identity.invitation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateInvitationRequest(
    @NotNull @Min(1) Integer maxUses,
    @NotNull @Min(1) Integer validDays
) {}
