package com.englishlearner.identity.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank String invitationCode,
    @NotBlank @Size(min = 3, max = 20) String username,
    @NotBlank @Email String email,
    @NotBlank @Size(min = 6, max = 20) String password,
    @NotBlank @Size(min = 6, max = 20) String confirmPassword
) {}
