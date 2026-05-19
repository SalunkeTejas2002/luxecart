package com.luxecart.product.dto.response;

import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoryResponse {

    private UUID id;
    private String name;
    private String slug;
    private String description;
}
