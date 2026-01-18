package com.englishlearner.notebook.social;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NotebookRatingRepository extends MongoRepository<NotebookRating, String> {
    Optional<NotebookRating> findByNotebookIdAndUsername(String notebookId, String username);
}
