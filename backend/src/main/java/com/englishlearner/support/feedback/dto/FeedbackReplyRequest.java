package com.englishlearner.support.feedback.dto;

import jakarta.validation.constraints.NotBlank;

public record FeedbackReplyRequest(@NotBlank String reply) {}
