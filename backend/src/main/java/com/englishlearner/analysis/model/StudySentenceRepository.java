package com.englishlearner.analysis.model;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface StudySentenceRepository extends MongoRepository<StudySentence, String> {
    List<StudySentence> findByChapterIdOrderByOrderAsc(String chapterId);
}
