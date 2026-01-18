package com.englishlearner.notebook.dto;

import jakarta.validation.constraints.Size;
import java.util.List;

public record UpdateNotebookRequest(
    @Size(max = 100) String title,
    @Size(max = 500) String description,
    List<String> tags,
    List<String> categories,
    Boolean isPublic,
    String coverImageUrl
) {}
