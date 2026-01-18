package com.englishlearner.notebook.dto;

public record LikeResponse(
    String notebookId,
    Long likeCount,
    boolean isLiked,
    Double hotScore
) {}
