package com.englishlearner.analysis.dto;

import com.englishlearner.analysis.model.AnalysisStatus;
import java.time.LocalDateTime;

public record AnalysisProgressResponse(
    String taskId,
    AnalysisStatus status,
    int progress,
    String currentStep,
    LocalDateTime startedAt
) {}
