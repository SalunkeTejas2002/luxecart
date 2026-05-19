package com.luxecart.product.client;

import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ReviewServiceClientFallback implements ReviewServiceClient {

    @Override
    public ReviewSummaryDto getReviewSummary(UUID productId) {
        return null;
    }
}
