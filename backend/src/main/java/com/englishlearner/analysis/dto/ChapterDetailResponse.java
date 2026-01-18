package com.englishlearner.analysis.dto;

import java.util.List;

public record ChapterDetailResponse(
    String id,
    String title,
    String summary,
    List<SentenceResponse> sentences,
    List<QuizResponse> quizzes
) {}
