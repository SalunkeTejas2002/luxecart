package com.luxecart.product.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Map;
import lombok.Data;

@Data
public class ProductVariantRequest {

    @NotBlank(message = "Variant SKU is required")
    @Size(max = 80)
    private String sku;

    @NotBlank(message = "Variant name is required")
    @Size(max = 150)
    private String name;

    private Map<String, String> attributes;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal price;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal discountPrice;

    private Integer stockQuantity = 0;
}
