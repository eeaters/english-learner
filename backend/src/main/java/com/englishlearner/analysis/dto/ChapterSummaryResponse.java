package com.englishlearner.analysis.dto;

public record ChapterSummaryResponse(
    String id,
    int order,
    String title,
    String summary,
    int sentenceCount,
    int quizCount,
    int difficultyLevel,
    boolean isCompleted
) {}
