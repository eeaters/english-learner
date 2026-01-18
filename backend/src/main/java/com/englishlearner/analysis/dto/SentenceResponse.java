package com.englishlearner.analysis.dto;

import java.util.List;

public record SentenceResponse(
    String sentenceEn,
    String sentenceCn,
    int difficulty,
    List<String> vocabulary
) {}
