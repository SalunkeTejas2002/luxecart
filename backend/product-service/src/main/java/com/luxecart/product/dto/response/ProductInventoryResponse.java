package com.luxecart.product.dto.response;

import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductInventoryResponse {

    private UUID id;
    private UUID variantId;
    private Integer quantityAvailable;
    private Integer quantityReserved;
    private String warehouseSku;
}
