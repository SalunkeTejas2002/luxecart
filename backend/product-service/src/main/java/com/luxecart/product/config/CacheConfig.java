package com.luxecart.product.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

@Configuration
@EnableCaching
public class CacheConfig {

    public static final String CACHE_PRODUCTS = "products";
    public static final String CACHE_PRODUCT_DETAIL = "product-detail";
    public static final String CACHE_FEATURED = "product-featured";
    public static final String CACHE_TRENDING = "product-trending";
    public static final String CACHE_BEST_SELLERS = "product-best-sellers";

    @Bean
    public RedisCacheManager cacheManager(
            RedisConnectionFactory connectionFactory,
            @Value("${luxecart.product.cache.product-list-ttl:600000}") long listTtlMs,
            @Value("${luxecart.product.cache.product-detail-ttl:1800000}") long detailTtlMs) {

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig.entryTtl(Duration.ofMillis(listTtlMs)))
                .withCacheConfiguration(CACHE_PRODUCT_DETAIL, defaultConfig.entryTtl(Duration.ofMillis(detailTtlMs)))
                .withCacheConfiguration(CACHE_FEATURED, defaultConfig.entryTtl(Duration.ofMillis(listTtlMs)))
                .withCacheConfiguration(CACHE_TRENDING, defaultConfig.entryTtl(Duration.ofMillis(listTtlMs)))
                .withCacheConfiguration(CACHE_BEST_SELLERS, defaultConfig.entryTtl(Duration.ofMillis(listTtlMs)))
                .build();
    }
}
