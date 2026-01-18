package com.englishlearner.learning.model;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LearningProgressRepository extends MongoRepository<LearningProgress, String> {
    Optional<LearningProgress> findByNotebookIdAndUsername(String notebookId, String username);
}
