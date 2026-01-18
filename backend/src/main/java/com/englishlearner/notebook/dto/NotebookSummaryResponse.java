package com.englishlearner.notebook.dto;

import java.time.LocalDateTime;
import java.util.List;

public record NotebookSummaryResponse(
    String id,
    String title,
    String description,
    String owner,
    boolean isPublic,
    Boolean publicApproved,
    String filePath,
    String originalFilename,
    List<String> tags,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    boolean fileExists,
    boolean analyzed
) {}
