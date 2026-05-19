package com.luxecart.auth.service;

import com.luxecart.auth.config.AuthProperties;
import com.luxecart.auth.dto.request.ForgotPasswordRequest;
import com.luxecart.auth.dto.request.LoginRequest;
import com.luxecart.auth.dto.request.RegisterRequest;
import com.luxecart.auth.dto.request.ResetPasswordRequest;
import com.luxecart.auth.dto.response.AuthTokenResponse;
import com.luxecart.auth.dto.response.MessageResponse;
import com.luxecart.auth.dto.response.UserResponse;
import com.luxecart.auth.entity.PasswordResetToken;
import com.luxecart.auth.entity.Role;
import com.luxecart.auth.entity.User;
import com.luxecart.auth.exception.AuthException;
import com.luxecart.auth.exception.ErrorCode;
import com.luxecart.auth.mapper.UserMapper;
import com.luxecart.auth.repository.PasswordResetTokenRepository;
import com.luxecart.auth.repository.RoleRepository;
import com.luxecart.auth.repository.UserRepository;
import com.luxecart.auth.util.TokenHashUtil;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String ROLE_USER = "ROLE_USER";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final UserMapper userMapper;
    private final AuthProperties authProperties;

    @Transactional
    public AuthTokenResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new AuthException(
                    ErrorCode.EMAIL_ALREADY_EXISTS, "Email is already registered", HttpStatus.CONFLICT);
        }

        Role userRole = roleRepository.findByName(ROLE_USER)
                .orElseThrow(() -> new AuthException(
                        ErrorCode.INTERNAL_ERROR, "Default role not configured", HttpStatus.INTERNAL_SERVER_ERROR));

        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .accountNonLocked(true)
                .emailVerified(false)
                .roles(Set.of(userRole))
                .build();

        userRepository.save(user);
        log.info("User registered userId={} email={}", user.getId(), email);

        return tokenService.issueTokenPair(user);
    }

    @Transactional(readOnly = true)
    public AuthTokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().trim().toLowerCase(),
                        request.getPassword()));

        User user = (User) authentication.getPrincipal();
        log.info("User logged in userId={}", user.getId());
        return tokenService.issueTokenPair(user);
    }

    @Transactional
    public AuthTokenResponse refresh(String rawRefreshToken) {
        return tokenService.rotateRefreshToken(rawRefreshToken);
    }

    @Transactional
    public MessageResponse logout(String rawRefreshToken) {
        User user = getCurrentUser();
        tokenService.revokeRefreshToken(rawRefreshToken);
        tokenService.revokeAllUserTokens(user.getId());
        SecurityContextHolder.clearContext();
        log.info("User logged out userId={}", user.getId());
        return MessageResponse.builder().message("Logged out successfully").build();
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile() {
        return userMapper.toResponse(getCurrentUser());
    }

    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            passwordResetTokenRepository.markAllUsedByUserId(user.getId());

            String rawToken = generateSecureToken();
            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .user(user)
                    .tokenHash(TokenHashUtil.hash(rawToken))
                    .expiresAt(Instant.now().plusMillis(authProperties.getPasswordResetExpirationMs()))
                    .used(false)
                    .build();
            passwordResetTokenRepository.save(resetToken);

            // Structure ready for notification-service integration
            log.info("Password reset token generated for userId={} token={}", user.getId(), maskToken(rawToken));
        });

        return MessageResponse.builder()
                .message("If the email exists, a password reset link has been sent")
                .build();
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        String tokenHash = TokenHashUtil.hash(request.getToken());
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenHashAndUsedFalse(tokenHash)
                .orElseThrow(() -> new AuthException(
                        ErrorCode.INVALID_TOKEN, "Invalid or expired reset token", HttpStatus.BAD_REQUEST));

        if (resetToken.isUsed() || resetToken.isExpired()) {
            throw new AuthException(
                    ErrorCode.TOKEN_EXPIRED, "Invalid or expired reset token", HttpStatus.BAD_REQUEST);
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setAccountNonLocked(true);
        resetToken.setUsed(true);

        passwordResetTokenRepository.save(resetToken);
        userRepository.save(user);
        tokenService.revokeAllUserTokens(user.getId());

        log.info("Password reset completed userId={}", user.getId());
        return MessageResponse.builder().message("Password has been reset successfully").build();
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            throw new AuthException(ErrorCode.UNAUTHORIZED, "Not authenticated", HttpStatus.UNAUTHORIZED);
        }
        return user;
    }

    private String generateSecureToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String maskToken(String token) {
        if (token == null || token.length() < 8) {
            return "****";
        }
        return token.substring(0, 4) + "****";
    }
}
