package com.englishlearner.analysis.dto;

import jakarta.validation.constraints.NotBlank;

public record SubmitAnalysisRequest(@NotBlank String notebookId) {}
