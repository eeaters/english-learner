package com.englishlearner.learning.dto;

public record LearningQuestionResponse(
    String id,
    String sentenceCn,
    String sentenceEn,
    String cloze
) {}
