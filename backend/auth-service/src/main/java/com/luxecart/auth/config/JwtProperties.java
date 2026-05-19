package com.luxecart.auth.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "luxecart.jwt")
public class JwtProperties {

    private String secret;
    private String issuer = "luxecart-auth-service";
    private long accessTokenExpirationMs = 900_000L;
    private long refreshTokenExpirationMs = 604_800_000L;
}
