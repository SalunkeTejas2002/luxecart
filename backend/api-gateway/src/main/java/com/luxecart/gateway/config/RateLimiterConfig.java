package com.luxecart.gateway.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * Redis-backed rate limiting beans. Active only when
 * {@code luxecart.gateway.rate-limit.enabled=true}.
 *
 * <p>To apply globally, add to Config Server {@code api-gateway.yml}:
 * <pre>
 * spring.cloud.gateway.default-filters:
 *   - name: RequestRateLimiter
 *     args:
 *       redis-rate-limiter.replenishRate: ${luxecart.gateway.rate-limit.replenish-rate}
 *       redis-rate-limiter.burstCapacity: ${luxecart.gateway.rate-limit.burst-capacity}
 *       redis-rate-limiter.requestedTokens: ${luxecart.gateway.rate-limit.requested-tokens}
 *       key-resolver: "#{@ipKeyResolver}"
 * </pre>
 */
@Configuration
@ConditionalOnProperty(name = "luxecart.gateway.rate-limit.enabled", havingValue = "true")
public class RateLimiterConfig {

    private final GatewayProperties gatewayProperties;

    public RateLimiterConfig(GatewayProperties gatewayProperties) {
        this.gatewayProperties = gatewayProperties;
    }

    @Bean
    public RedisRateLimiter redisRateLimiter() {
        GatewayProperties.RateLimit rateLimit = gatewayProperties.getRateLimit();
        return new RedisRateLimiter(
                rateLimit.getReplenishRate(),
                rateLimit.getBurstCapacity(),
                rateLimit.getRequestedTokens()
        );
    }

    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String clientIp = exchange.getRequest().getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
            return Mono.just(clientIp);
        };
    }

    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            return Mono.just(userId != null ? userId : "anonymous");
        };
    }
}
