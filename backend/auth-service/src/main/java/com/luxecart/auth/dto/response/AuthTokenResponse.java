package com.luxecart.auth.dto.response;

import java.time.Instant;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthTokenResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
    private Instant accessTokenExpiresAt;
    private Instant refreshTokenExpiresAt;
    private UserResponse user;
}
