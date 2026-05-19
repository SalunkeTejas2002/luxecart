package com.luxecart.gateway.filter;

import com.luxecart.gateway.config.GatewayProperties;
import com.luxecart.gateway.util.PathMatcherUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * JWT authentication placeholder. When {@code luxecart.gateway.security.jwt-enabled=false}
 * (default), public paths pass through and protected paths receive {@code X-Auth-Mode: passthrough}.
 * Enable JWT in Phase 1 (auth-service) and implement RS256 validation here.
 */
@Component
public class JwtAuthenticationGlobalFilter implements GlobalFilter, Ordered {

    private static final String AUTH_MODE_HEADER = "X-Auth-Mode";
    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String ROLES_HEADER = "X-Roles";

    private final GatewayProperties gatewayProperties;

    public JwtAuthenticationGlobalFilter(GatewayProperties gatewayProperties) {
        this.gatewayProperties = gatewayProperties;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (PathMatcherUtil.matchesAny(path, gatewayProperties.getSecurity().getPublicPaths())) {
            return chain.filter(exchange);
        }

        if (!gatewayProperties.getSecurity().isJwtEnabled()) {
            ServerHttpRequest passthrough = exchange.getRequest().mutate()
                    .header(AUTH_MODE_HEADER, "passthrough")
                    .build();
            return chain.filter(exchange.mutate().request(passthrough).build());
        }

        String authorization = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        // Placeholder: replace with JWKS validation against auth-service in Phase 1
        String token = authorization.substring(7);
        if (token.isBlank()) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        ServerHttpRequest authenticated = exchange.getRequest().mutate()
                .header(AUTH_MODE_HEADER, "jwt-placeholder")
                .header(USER_ID_HEADER, "placeholder-user-id")
                .header(ROLES_HEADER, "ROLE_CUSTOMER")
                .build();

        return chain.filter(exchange.mutate().request(authenticated).build());
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
