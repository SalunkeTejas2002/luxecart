package com.luxecart.product.dto.response;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReviewSummaryResponse {

    private BigDecimal averageRating;
    private Integer totalReviews;
}
