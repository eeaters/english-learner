package com.englishlearner.notebook.dto;

public record FavoriteResponse(
    String notebookId,
    Long favoriteCount,
    boolean isFavorited,
    Double hotScore
) {}
