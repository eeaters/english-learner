package com.englishlearner.analysis.model;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChapterRepository extends MongoRepository<Chapter, String> {
    List<Chapter> findByNotebookIdOrderByOrderAsc(String notebookId);
}
