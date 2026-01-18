package com.englishlearner.analysis.model;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AnalysisTaskRepository extends MongoRepository<AnalysisTask, String> {
    Optional<AnalysisTask> findByNotebookId(String notebookId);
}
