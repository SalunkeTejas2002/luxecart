package com.luxecart.product.dto.response;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductVariantResponse {

    private UUID id;
    private String sku;
    private String name;
    private Map<String, String> attributes;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer stockQuantity;
    private boolean active;
}
