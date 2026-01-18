package com.englishlearner.support.feedback.dto;

import jakarta.validation.constraints.NotBlank;

public record FeedbackRequest(
    @NotBlank String title,
    @NotBlank String type,
    @NotBlank String content,
    String notebookId
) {}
