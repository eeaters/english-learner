package com.englishlearner.learning.dto;

import java.time.LocalDateTime;

public record LearningProgressResponse(
    int completedSentences,
    int totalSessions,
    double averageScore,
    long totalStudySeconds,
    LocalDateTime lastStudyAt
) {}
