package com.luxecart.product.dto.response;

import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductImageResponse {

    private UUID id;
    private String url;
    private String altText;
    private Integer sortOrder;
    private boolean primaryImage;
}
