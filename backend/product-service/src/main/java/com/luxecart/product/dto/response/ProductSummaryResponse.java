package com.luxecart.product.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductSummaryResponse {

    private UUID id;
    private String title;
    private String slug;
    private String shortDescription;
    private String brand;
    private String categorySlug;
    private String categoryName;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer stockQuantity;
    private String sku;
    private BigDecimal rating;
    private Integer totalReviews;
    private String thumbnail;
    private boolean featured;
    private boolean trending;
    private boolean bestSeller;
    private Instant createdAt;
}
