package com.luxecart.product.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class CreateProductRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255)
    private String title;

    @Size(max = 280)
    private String slug;

    @Size(max = 500)
    private String shortDescription;

    private String description;

    @Size(max = 120)
    private String brand;

    @NotNull(message = "Category ID is required")
    private UUID categoryId;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal discountPrice;

    @Min(0)
    private Integer stockQuantity = 0;

    @NotBlank(message = "SKU is required")
    @Size(max = 80)
    private String sku;

    @Size(max = 500)
    private String thumbnail;

    private boolean featured;
    private boolean trending;
    private boolean bestSeller;

    @Valid
    private List<ProductImageRequest> images;

    @Valid
    private List<ProductVariantRequest> variants;
}
