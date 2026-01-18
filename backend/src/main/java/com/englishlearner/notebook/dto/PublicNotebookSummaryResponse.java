package com.englishlearner.notebook.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PublicNotebookSummaryResponse(
    String id,
    String title,
    String description,
    String coverImageUrl,
    String owner,
    Integer difficultyLevel,
    List<String> categories,
    Long viewCount,
    Long cloneCount,
    Double averageRating,
    Integer ratingCount,
    Double hotScore,
    boolean isPublic,
    LocalDateTime createdAt
) {}
