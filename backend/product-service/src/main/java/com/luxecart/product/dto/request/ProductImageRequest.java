package com.luxecart.product.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductImageRequest {

    @NotBlank(message = "Image URL is required")
    @Size(max = 500)
    private String url;

    @Size(max = 255)
    private String altText;

    private Integer sortOrder = 0;

    private boolean primaryImage = false;
}
