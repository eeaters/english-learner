package com.englishlearner.analysis.model;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface QuizQuestionRepository extends MongoRepository<QuizQuestion, String> {
    List<QuizQuestion> findByChapterId(String chapterId);
}
