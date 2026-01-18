package com.englishlearner.identity.invitation;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InvitationCodeRepository extends MongoRepository<InvitationCode, String> {
    Optional<InvitationCode> findByCode(String code);

    List<InvitationCode> findByCreatedBy(String createdBy);
}
