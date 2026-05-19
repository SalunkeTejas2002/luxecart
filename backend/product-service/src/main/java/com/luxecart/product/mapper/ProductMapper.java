package com.luxecart.product.mapper;

import com.luxecart.product.dto.request.ProductImageRequest;
import com.luxecart.product.dto.request.ProductVariantRequest;
import com.luxecart.product.dto.response.CategoryResponse;
import com.luxecart.product.dto.response.ProductDetailResponse;
import com.luxecart.product.dto.response.ProductImageResponse;
import com.luxecart.product.dto.response.ProductInventoryResponse;
import com.luxecart.product.dto.response.ProductSummaryResponse;
import com.luxecart.product.dto.response.ProductVariantResponse;
import com.luxecart.product.dto.response.ReviewSummaryResponse;
import com.luxecart.product.entity.Category;
import com.luxecart.product.entity.Product;
import com.luxecart.product.entity.ProductImage;
import com.luxecart.product.entity.ProductInventory;
import com.luxecart.product.entity.ProductVariant;
import java.util.Collections;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    CategoryResponse toCategoryResponse(Category category);

    @Mapping(target = "categorySlug", source = "category.slug")
    @Mapping(target = "categoryName", source = "category.name")
    ProductSummaryResponse toSummary(Product product);

    @Mapping(target = "category", source = "category")
    @Mapping(target = "reviewSummary", source = "product", qualifiedByName = "toReviewSummary")
    @Mapping(target = "images", source = "images")
    @Mapping(target = "variants", source = "variants")
    @Mapping(target = "inventory", source = "inventoryRecords")
    ProductDetailResponse toDetail(Product product);

    ProductImageResponse toImageResponse(ProductImage image);

    @Mapping(target = "stockQuantity", ignore = true)
    ProductVariantResponse toVariantResponse(ProductVariant variant);

    ProductInventoryResponse toInventoryResponse(ProductInventory inventory);

    ProductImage toImageEntity(ProductImageRequest request);

    ProductVariant toVariantEntity(ProductVariantRequest request);

    List<ProductSummaryResponse> toSummaryList(List<Product> products);

    @Named("toReviewSummary")
    default ReviewSummaryResponse toReviewSummary(Product product) {
        return ReviewSummaryResponse.builder()
                .averageRating(product.getRating())
                .totalReviews(product.getTotalReviews())
                .build();
    }

    default List<ProductImageResponse> mapImages(List<ProductImage> images) {
        if (images == null) {
            return Collections.emptyList();
        }
        return images.stream().map(this::toImageResponse).toList();
    }

    default List<ProductVariantResponse> mapVariants(List<ProductVariant> variants) {
        if (variants == null) {
            return Collections.emptyList();
        }
        return variants.stream().map(this::toVariantResponse).toList();
    }

    default List<ProductInventoryResponse> mapInventory(List<ProductInventory> inventory) {
        if (inventory == null) {
            return Collections.emptyList();
        }
        return inventory.stream().map(inv -> ProductInventoryResponse.builder()
                .id(inv.getId())
                .variantId(inv.getVariant() != null ? inv.getVariant().getId() : null)
                .quantityAvailable(inv.getQuantityAvailable())
                .quantityReserved(inv.getQuantityReserved())
                .warehouseSku(inv.getWarehouseSku())
                .build()).toList();
    }
}
