package com.luxecart.product.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductDetailResponse {

    private UUID id;
    private String title;
    private String slug;
    private String shortDescription;
    private String description;
    private String brand;
    private CategoryResponse category;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer stockQuantity;
    private String sku;
    private String thumbnail;
    private boolean featured;
    private boolean trending;
    private boolean bestSeller;
    private boolean active;
    private ReviewSummaryResponse reviewSummary;
    private List<ProductImageResponse> images;
    private List<ProductVariantResponse> variants;
    private List<ProductInventoryResponse> inventory;
    private Instant createdAt;
    private Instant updatedAt;
}
