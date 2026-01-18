package com.englishlearner.learning.model;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface LearningSessionRepository extends MongoRepository<LearningSession, String> {
}
