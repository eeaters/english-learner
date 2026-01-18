package com.englishlearner.identity.user;

import com.englishlearner.common.exception.BusinessException;
import com.englishlearner.common.exception.ErrorCode;
import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public User createUser(User user, String rawPassword, String invitationCode) {
        if (repository.findByUsername(user.getUsername()).isPresent()) {
            throw new BusinessException(ErrorCode.CONFLICT, "用户名已存在");
        }
        if (repository.findByEmail(user.getEmail()).isPresent()) {
            throw new BusinessException(ErrorCode.CONFLICT, "邮箱已存在");
        }
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole("USER");
        user.setInvitationCode(invitationCode);
        user.setCreatedAt(LocalDateTime.now());
        return repository.save(user);
    }

    public User authenticate(String username, String password) {
        User user = repository.findByUsername(username)
            .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "用户名或密码错误"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }
        user.setLastLoginAt(LocalDateTime.now());
        repository.save(user);
        return user;
    }

    public User getByUsername(String username) {
        return repository.findByUsername(username)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "用户不存在"));
    }

    public User resetPassword(String email, String newPassword) {
        User user = repository.findByEmail(email)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "邮箱不存在"));
        user.setPassword(passwordEncoder.encode(newPassword));
        return repository.save(user);
    }
}
