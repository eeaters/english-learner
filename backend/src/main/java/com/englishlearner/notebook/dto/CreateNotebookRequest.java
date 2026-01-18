package com.englishlearner.notebook.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateNotebookRequest(
    @NotBlank @Size(max = 100) String title,
    @Size(max = 500) String description,
    List<String> tags,
    List<String> categories
) {}
