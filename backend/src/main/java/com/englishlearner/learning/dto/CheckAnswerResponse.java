package com.englishlearner.learning.dto;

public record CheckAnswerResponse(
    boolean correct,
    String correctAnswer
) {}
