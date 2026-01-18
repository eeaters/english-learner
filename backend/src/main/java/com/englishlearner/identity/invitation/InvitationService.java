package com.englishlearner.identity.invitation;

import com.englishlearner.common.exception.BusinessException;
import com.englishlearner.common.exception.ErrorCode;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class InvitationService {
    private static final String ALPHANUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 8;
    private final SecureRandom random = new SecureRandom();

    private final InvitationCodeRepository repository;

    public InvitationService(InvitationCodeRepository repository) {
        this.repository = repository;
    }

    public InvitationCode create(String createdBy, int maxUses, int validDays) {
        InvitationCode code = new InvitationCode();
        code.setCode(generateUniqueCode());
        code.setMaxUses(maxUses);
        code.setUsedCount(0);
        code.setCreatedBy(createdBy);
        code.setCreatedAt(LocalDateTime.now());
        code.setExpiresAt(LocalDateTime.now().plusDays(validDays));
        return repository.save(code);
    }

    public InvitationCode validate(String code) {
        InvitationCode invitation = repository.findByCode(code)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "邀请码不存在"));
        if (invitation.getUsedCount() >= invitation.getMaxUses()) {
            throw new BusinessException(ErrorCode.CONFLICT, "邀请码已达使用上限");
        }
        if (invitation.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.CONFLICT, "邀请码已过期");
        }
        return invitation;
    }

    public void consume(String code) {
        InvitationCode invitation = validate(code);
        invitation.setUsedCount(invitation.getUsedCount() + 1);
        repository.save(invitation);
    }

    public List<InvitationCode> listByCreator(String createdBy) {
        return repository.findByCreatedBy(createdBy);
    }

    public void delete(String id, String username) {
        InvitationCode invitation = repository.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "邀请码不存在"));
        if (!username.equals(invitation.getCreatedBy())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权删除该邀请码");
        }
        repository.deleteById(id);
    }

    private String generateUniqueCode() {
        String code;
        do {
            code = randomCode();
        } while (repository.findByCode(code).isPresent());
        return code;
    }

    private String randomCode() {
        StringBuilder builder = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            builder.append(ALPHANUM.charAt(random.nextInt(ALPHANUM.length())));
        }
        return builder.toString();
    }
}
