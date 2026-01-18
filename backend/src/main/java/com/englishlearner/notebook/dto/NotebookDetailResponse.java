package com.englishlearner.notebook.dto;

import java.time.LocalDateTime;
import java.util.List;

public record NotebookDetailResponse(
    String id,
    String title,
    String description,
    String owner,
    boolean isPublic,
    Boolean publicApproved,
    String publicReviewNote,
    String filePath,
    String originalFilename,
    long fileSize,
    List<String> tags,
    List<String> categories,
    String coverImageUrl,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    boolean fileExists,
    boolean analyzed
) {}
