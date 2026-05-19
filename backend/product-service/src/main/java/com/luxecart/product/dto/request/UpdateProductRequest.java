package com.luxecart.product.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class UpdateProductRequest {

    @Size(max = 255)
    private String title;

    @Size(max = 280)
    private String slug;

    @Size(max = 500)
    private String shortDescription;

    private String description;

    @Size(max = 120)
    private String brand;

    private UUID categoryId;

    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal price;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal discountPrice;

    @Min(0)
    private Integer stockQuantity;

    @Size(max = 80)
    private String sku;

    @Size(max = 500)
    private String thumbnail;

    private Boolean featured;
    private Boolean trending;
    private Boolean bestSeller;
    private Boolean active;

    @Valid
    private List<ProductImageRequest> images;

    @Valid
    private List<ProductVariantRequest> variants;
}
