package com.englishlearner.notebook.social;

import java.time.LocalDateTime;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserInteractionRepository extends MongoRepository<UserInteraction, String> {
    boolean existsByNotebookIdAndUsernameAndTypeAndCreatedAtAfter(
        String notebookId,
        String username,
        InteractionType type,
        LocalDateTime after
    );
}
