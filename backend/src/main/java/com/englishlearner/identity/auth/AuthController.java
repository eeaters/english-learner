package com.englishlearner.identity.auth;

import com.englishlearner.common.dto.ApiResponse;
import com.englishlearner.common.exception.BusinessException;
import com.englishlearner.common.exception.ErrorCode;
import com.englishlearner.identity.auth.dto.ForgotPasswordRequest;
import com.englishlearner.identity.auth.dto.LoginRequest;
import com.englishlearner.identity.auth.dto.RefreshRequest;
import com.englishlearner.identity.auth.dto.RegisterRequest;
import com.englishlearner.identity.auth.dto.TokenResponse;
import com.englishlearner.identity.auth.dto.UserProfileResponse;
import com.englishlearner.identity.invitation.InvitationService;
import com.englishlearner.identity.user.User;
import com.englishlearner.identity.user.UserMapper;
import com.englishlearner.identity.user.UserService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final UserMapper userMapper;
    private final InvitationService invitationService;
    private final AuthService authService;

    public AuthController(UserService userService,
                          UserMapper userMapper,
                          InvitationService invitationService,
                          AuthService authService) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.invitationService = invitationService;
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<TokenResponse> register(@Valid @RequestBody RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "两次密码输入不一致");
        }
        invitationService.validate(request.invitationCode());
        User user = userMapper.toEntity(request);
        User created = userService.createUser(user, request.password(), request.invitationCode());
        invitationService.consume(request.invitationCode());
        TokenResponse tokens = authService.issueTokens(created);
        return ApiResponse.created("注册成功", tokens);
    }

    @PostMapping("/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.authenticate(request.username(), request.password());
        return ApiResponse.success(authService.issueTokens(user));
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> me(Principal principal) {
        User user = userService.getByUsername(principal.getName());
        UserProfileResponse profile = new UserProfileResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole(),
            user.getCreatedAt(),
            user.getLastLoginAt()
        );
        return ApiResponse.success(profile);
    }

    @PostMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        throw new com.englishlearner.common.exception.BusinessException(
            com.englishlearner.common.exception.ErrorCode.SERVICE_UNAVAILABLE,
            "密码重置功能暂未开放，请稍后再试"
        );
        // TODO: 实现邮件发送功能后启用此端点
        // String newPassword = authService.generateRandomPassword();
        // userService.resetPassword(request.email(), newPassword);
        // 发送包含新密码的邮件
        // return ApiResponse.success(null);
    }

    @PostMapping("/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ApiResponse.success(authService.refresh(request.refreshToken()));
    }
}
