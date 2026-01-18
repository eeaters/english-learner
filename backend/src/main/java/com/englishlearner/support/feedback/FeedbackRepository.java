package com.englishlearner.support.feedback;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FeedbackRepository extends MongoRepository<Feedback, String> {
    List<Feedback> findByUserIdOrderByCreatedAtDesc(String userId);
    long countByUserIdAndCreatedAtAfter(String userId, LocalDateTime after);
}
