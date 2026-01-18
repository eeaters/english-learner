package com.englishlearner.analysis.dto;

import java.util.List;

public record AnalysisResultResponse(
    String summary,
    List<String> keyTopics,
    Integer difficultyLevel,
    List<ChapterSummaryResponse> chapters
) {}
