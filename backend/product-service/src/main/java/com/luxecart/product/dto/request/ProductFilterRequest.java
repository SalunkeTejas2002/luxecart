package com.luxecart.product.dto.request;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ProductFilterRequest {

    private String search;
    private String categorySlug;
    private String brand;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private BigDecimal minRating;
    private Boolean featured;
    private Boolean trending;
    private Boolean bestSeller;
}
