package com.englishlearner.identity.invitation.dto;

import jakarta.validation.constraints.NotBlank;

public record ValidateInvitationRequest(@NotBlank String code) {}
