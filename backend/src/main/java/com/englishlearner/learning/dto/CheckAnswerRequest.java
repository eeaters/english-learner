package com.englishlearner.learning.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckAnswerRequest(
    @NotBlank String sentenceId,
    @NotBlank String answer
) {}
