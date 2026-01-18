package com.englishlearner.analysis.dto;

import com.englishlearner.analysis.model.AnalysisStatus;

public record SubmitAnalysisResponse(
    String taskId,
    AnalysisStatus status,
    int estimatedTime
) {}
