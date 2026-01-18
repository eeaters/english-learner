package com.englishlearner.notebook.dto;

public record CloneNotebookRequest(
    String newTitle,
    Boolean includeLearningContent
) {}
