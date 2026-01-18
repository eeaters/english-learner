package com.englishlearner.notebook.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PublicNotebookDetailResponse(
    String id,
    String title,
    String description,
    String coverImageUrl,
    String owner,
    Integer difficultyLevel,
    List<String> categories,
    List<String> tags,
    Long viewCount,
    Long cloneCount,
    Long likeCount,
    Long favoriteCount,
    Double averageRating,
    Integer ratingCount,
    Integer chapterCount,
    Double hotScore,
    boolean isPublic,
    LocalDateTime createdAt,
    boolean isOwner,
    boolean isCloned,
    boolean isLiked,
    boolean isFavorited,
    Integer userRating
) {}
