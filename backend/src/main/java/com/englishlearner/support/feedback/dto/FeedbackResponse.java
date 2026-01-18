package com.englishlearner.support.feedback.dto;

import java.time.LocalDateTime;

public record FeedbackResponse(
    String id,
    String title,
    String type,
    String content,
    String status,
    String notebookId,
    String reply,
    LocalDateTime createdAt
) {}
