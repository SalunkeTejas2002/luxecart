package com.luxecart.auth.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "luxecart.auth")
public class AuthProperties {

    private long passwordResetExpirationMs = 3_600_000L;
}
