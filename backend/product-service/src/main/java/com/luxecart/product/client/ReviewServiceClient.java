package com.luxecart.product.client;

import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Placeholder Feign client for review-service integration (Phase 4).
 * Ratings are denormalized on {@code products} until review-service is live.
 */
@FeignClient(name = "review-service", fallback = ReviewServiceClientFallback.class)
public interface ReviewServiceClient {

    @GetMapping("/internal/v1/reviews/products/{productId}/summary")
    ReviewSummaryDto getReviewSummary(@PathVariable UUID productId);

    record ReviewSummaryDto(java.math.BigDecimal averageRating, Integer totalReviews) {
    }
}
