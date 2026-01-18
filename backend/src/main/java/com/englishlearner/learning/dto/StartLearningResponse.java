package com.englishlearner.learning.dto;

import com.englishlearner.learning.model.LearningMode;
import java.util.List;

public record StartLearningResponse(
    String sessionId,
    LearningMode mode,
    int totalCount,
    List<LearningQuestionResponse> questions
) {}
