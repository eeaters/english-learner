package com.englishlearner.analysis.model;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AnalysisResultRepository extends MongoRepository<AnalysisResult, String> {
    Optional<AnalysisResult> findByTaskId(String taskId);
}
