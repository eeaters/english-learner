package com.englishlearner.notebook.dto;

public record RatingResponse(
    String notebookId,
    Double averageRating,
    Integer ratingCount,
    Integer userRating
) {}
