package com.englishlearner.identity.auth;

import com.englishlearner.common.exception.BusinessException;
import com.englishlearner.common.exception.ErrorCode;
import com.englishlearner.common.security.JwtProperties;
import com.englishlearner.common.security.JwtTokenProvider;
import com.englishlearner.identity.auth.dto.TokenResponse;
import com.englishlearner.identity.user.User;
import com.englishlearner.identity.user.UserService;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int RESET_PASSWORD_LENGTH = 12;

    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserService userService;
    private final JwtProperties jwtProperties;

    public AuthService(JwtTokenProvider tokenProvider,
                       RefreshTokenRepository refreshTokenRepository,
                       UserService userService,
                       JwtProperties jwtProperties) {
        this.tokenProvider = tokenProvider;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userService = userService;
        this.jwtProperties = jwtProperties;
    }

    public TokenResponse issueTokens(User user) {
        String accessToken = tokenProvider.createAccessToken(user.getUsername(), List.of(user.getRole()));
        String refreshToken = tokenProvider.createRefreshToken(user.getUsername());

        RefreshToken record = new RefreshToken();
        record.setToken(refreshToken);
        record.setUsername(user.getUsername());
        record.setUsed(false);
        record.setCreatedAt(LocalDateTime.now());
        record.setExpiresAt(LocalDateTime.now().plusSeconds(jwtProperties.refreshTokenSeconds()));
        refreshTokenRepository.save(record);

        return new TokenResponse(accessToken, refreshToken);
    }

    public TokenResponse refresh(String refreshToken) {
        RefreshToken record = refreshTokenRepository.findByToken(refreshToken)
            .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "Refresh Token无效"));
        if (record.isUsed()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Refresh Token已使用");
        }
        if (record.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Refresh Token已过期");
        }
        record.setUsed(true);
        refreshTokenRepository.save(record);

        User user = userService.getByUsername(record.getUsername());
        return issueTokens(user);
    }

    public String generateRandomPassword() {
        SecureRandom random = new SecureRandom();
        StringBuilder builder = new StringBuilder(RESET_PASSWORD_LENGTH);
        for (int i = 0; i < RESET_PASSWORD_LENGTH; i++) {
            builder.append(PASSWORD_CHARS.charAt(random.nextInt(PASSWORD_CHARS.length())));
        }
        return builder.toString();
    }
}
