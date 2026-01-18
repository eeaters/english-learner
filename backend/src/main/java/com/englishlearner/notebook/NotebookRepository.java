package com.englishlearner.notebook;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NotebookRepository extends MongoRepository<Notebook, String> {
    long countByOwner(String owner);

    Page<Notebook> findByIsPublicTrue(Pageable pageable);

    Optional<Notebook> findByIdAndIsPublicTrue(String id);

    Optional<Notebook> findByIdAndIsPublicTrueAndPublicApprovedTrue(String id);

    Page<Notebook> findByIsPublicTrueAndPublicApprovedFalse(Pageable pageable);

    Page<Notebook> findByIsPublicTrueAndPublicApprovedTrue(Pageable pageable);

    Optional<Notebook> findByOwnerAndTitle(String owner, String title);
}
