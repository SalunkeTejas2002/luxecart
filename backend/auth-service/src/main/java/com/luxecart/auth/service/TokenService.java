package com.luxecart.auth.service;

import com.luxecart.auth.config.JwtProperties;
import com.luxecart.auth.dto.response.AuthTokenResponse;
import com.luxecart.auth.entity.RefreshToken;
import com.luxecart.auth.entity.User;
import com.luxecart.auth.exception.AuthException;
import com.luxecart.auth.exception.ErrorCode;
import com.luxecart.auth.mapper.UserMapper;
import com.luxecart.auth.repository.RefreshTokenRepository;
import com.luxecart.auth.repository.UserRepository;
import com.luxecart.auth.util.JwtUtil;
import com.luxecart.auth.util.TokenHashUtil;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public AuthTokenResponse issueTokenPair(User user) {
        UUID familyId = UUID.randomUUID();
        TokenPair pair = createRefreshToken(user, familyId);
        return buildTokenResponse(user, pair.rawToken(), pair.expiresAt());
    }

    @Transactional
    public AuthTokenResponse rotateRefreshToken(String rawRefreshToken) {
        String tokenHash = TokenHashUtil.hash(rawRefreshToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new AuthException(
                        ErrorCode.INVALID_TOKEN, "Invalid refresh token", HttpStatus.UNAUTHORIZED));

        if (existing.isRevoked()) {
            revokeFamily(existing.getFamilyId());
            throw new AuthException(
                    ErrorCode.TOKEN_REUSE_DETECTED,
                    "Refresh token reuse detected; all sessions revoked",
                    HttpStatus.UNAUTHORIZED);
        }

        if (existing.isExpired()) {
            existing.setRevoked(true);
            refreshTokenRepository.save(existing);
            throw new AuthException(ErrorCode.TOKEN_EXPIRED, "Refresh token expired", HttpStatus.UNAUTHORIZED);
        }

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        User user = userRepository.findWithRolesById(existing.getUser().getId())
                .orElseThrow(() -> new AuthException(
                        ErrorCode.USER_NOT_FOUND, "User not found", HttpStatus.UNAUTHORIZED));
        TokenPair pair = createRefreshToken(user, existing.getFamilyId());
        return buildTokenResponse(user, pair.rawToken(), pair.expiresAt());
    }

    @Transactional
    public void revokeRefreshToken(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        String tokenHash = TokenHashUtil.hash(rawRefreshToken);
        refreshTokenRepository.findByTokenHashAndRevokedFalse(tokenHash).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });
    }

    @Transactional
    public void revokeAllUserTokens(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    private void revokeFamily(UUID familyId) {
        refreshTokenRepository.revokeAllByFamilyId(familyId);
    }

    private TokenPair createRefreshToken(User user, UUID familyId) {
        String rawToken = generateSecureToken();
        Instant expiresAt = Instant.now().plusMillis(jwtProperties.getRefreshTokenExpirationMs());
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(TokenHashUtil.hash(rawToken))
                .familyId(familyId)
                .expiresAt(expiresAt)
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);
        return new TokenPair(rawToken, expiresAt);
    }

    private AuthTokenResponse buildTokenResponse(User user, String rawRefreshToken, Instant refreshExpiresAt) {
        String accessToken = jwtUtil.generateAccessToken(user);
        return AuthTokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getAccessTokenExpirationSeconds())
                .accessTokenExpiresAt(jwtUtil.getAccessTokenExpiry())
                .refreshTokenExpiresAt(refreshExpiresAt)
                .user(userMapper.toResponse(user))
                .build();
    }

    private record TokenPair(String rawToken, Instant expiresAt) {
    }

    private String generateSecureToken() {
        byte[] bytes = new byte[48];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
