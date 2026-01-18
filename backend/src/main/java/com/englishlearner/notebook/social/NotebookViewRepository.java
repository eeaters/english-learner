package com.englishlearner.notebook.social;

import java.time.LocalDateTime;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NotebookViewRepository extends MongoRepository<NotebookView, String> {
    boolean existsByNotebookIdAndViewerAndCreatedAtAfter(String notebookId, String viewer, LocalDateTime after);
}
