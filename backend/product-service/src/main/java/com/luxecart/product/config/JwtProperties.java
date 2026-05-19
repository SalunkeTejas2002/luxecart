package com.luxecart.product.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "luxecart.jwt")
public class JwtProperties {

    private String secret;
    private String issuer = "luxecart-auth-service";
}
