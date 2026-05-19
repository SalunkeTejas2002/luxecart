package com.luxecart.product.service;

import com.luxecart.product.config.CacheConfig;
import com.luxecart.product.dto.request.CreateProductRequest;
import com.luxecart.product.dto.request.ProductFilterRequest;
import com.luxecart.product.dto.request.ProductImageRequest;
import com.luxecart.product.dto.request.ProductVariantRequest;
import com.luxecart.product.dto.request.UpdateProductRequest;
import com.luxecart.product.dto.response.PageResponse;
import com.luxecart.product.dto.response.ProductDetailResponse;
import com.luxecart.product.dto.response.ProductSummaryResponse;
import com.luxecart.product.dto.response.ProductVariantResponse;
import com.luxecart.product.entity.Category;
import com.luxecart.product.entity.Product;
import com.luxecart.product.entity.ProductImage;
import com.luxecart.product.entity.ProductInventory;
import com.luxecart.product.entity.ProductVariant;
import com.luxecart.product.exception.ErrorCode;
import com.luxecart.product.exception.ProductException;
import com.luxecart.product.mapper.ProductMapper;
import com.luxecart.product.repository.CategoryRepository;
import com.luxecart.product.repository.ProductRepository;
import com.luxecart.product.repository.specification.ProductSpecification;
import com.luxecart.product.util.SlugUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Transactional
    @CacheEvict(
            value = {
                CacheConfig.CACHE_PRODUCTS,
                CacheConfig.CACHE_PRODUCT_DETAIL,
                CacheConfig.CACHE_FEATURED,
                CacheConfig.CACHE_TRENDING,
                CacheConfig.CACHE_BEST_SELLERS
            },
            allEntries = true)
    public ProductDetailResponse createProduct(CreateProductRequest request) {
        validateUniqueSku(request.getSku(), null);
        String slug = resolveSlug(request.getSlug(), request.getTitle(), null);
        Category category = findActiveCategory(request.getCategoryId());

        Product product = Product.builder()
                .title(request.getTitle().trim())
                .slug(slug)
                .shortDescription(request.getShortDescription())
                .description(request.getDescription())
                .brand(request.getBrand())
                .category(category)
                .price(request.getPrice())
                .discountPrice(request.getDiscountPrice())
                .stockQuantity(request.getStockQuantity())
                .sku(request.getSku().trim())
                .thumbnail(request.getThumbnail())
                .featured(request.isFeatured())
                .trending(request.isTrending())
                .bestSeller(request.isBestSeller())
                .active(true)
                .build();

        applyImages(product, request.getImages());
        applyVariants(product, request.getVariants());
        syncProductInventory(product);

        Product saved = productRepository.save(product);
        return enrichDetail(productMapper.toDetail(saved));
    }

    @Transactional
    @CacheEvict(
            value = {
                CacheConfig.CACHE_PRODUCTS,
                CacheConfig.CACHE_PRODUCT_DETAIL,
                CacheConfig.CACHE_FEATURED,
                CacheConfig.CACHE_TRENDING,
                CacheConfig.CACHE_BEST_SELLERS
            },
            allEntries = true)
    public ProductDetailResponse updateProduct(UUID id, UpdateProductRequest request) {
        Product product = findActiveProductEntity(id);

        if (StringUtils.hasText(request.getSku()) && !product.getSku().equals(request.getSku())) {
            validateUniqueSku(request.getSku(), id);
            product.setSku(request.getSku().trim());
        }

        if (StringUtils.hasText(request.getTitle())) {
            product.setTitle(request.getTitle().trim());
        }

        if (request.getSlug() != null || request.getTitle() != null) {
            product.setSlug(resolveSlug(request.getSlug(), product.getTitle(), id));
        }

        if (request.getShortDescription() != null) {
            product.setShortDescription(request.getShortDescription());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getBrand() != null) {
            product.setBrand(request.getBrand());
        }
        if (request.getCategoryId() != null) {
            product.setCategory(findActiveCategory(request.getCategoryId()));
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getDiscountPrice() != null) {
            product.setDiscountPrice(request.getDiscountPrice());
        }
        if (request.getStockQuantity() != null) {
            product.setStockQuantity(request.getStockQuantity());
        }
        if (request.getThumbnail() != null) {
            product.setThumbnail(request.getThumbnail());
        }
        if (request.getFeatured() != null) {
            product.setFeatured(request.getFeatured());
        }
        if (request.getTrending() != null) {
            product.setTrending(request.getTrending());
        }
        if (request.getBestSeller() != null) {
            product.setBestSeller(request.getBestSeller());
        }
        if (request.getActive() != null) {
            product.setActive(request.getActive());
        }

        if (request.getImages() != null) {
            product.getImages().clear();
            applyImages(product, request.getImages());
        }

        if (request.getVariants() != null) {
            product.getVariants().clear();
            product.getInventoryRecords().clear();
            applyVariants(product, request.getVariants());
        }

        syncProductInventory(product);
        Product saved = productRepository.save(product);
        return enrichDetail(productMapper.toDetail(saved));
    }

    @Transactional
    @CacheEvict(
            value = {
                CacheConfig.CACHE_PRODUCTS,
                CacheConfig.CACHE_PRODUCT_DETAIL,
                CacheConfig.CACHE_FEATURED,
                CacheConfig.CACHE_TRENDING,
                CacheConfig.CACHE_BEST_SELLERS
            },
            allEntries = true)
    public void deleteProduct(UUID id) {
        Product product = findActiveProductEntity(id);
        product.setActive(false);
        productRepository.save(product);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_PRODUCT_DETAIL, key = "#id")
    public ProductDetailResponse getProductById(UUID id) {
        Product product = productRepository.findActiveDetailedById(id)
                .orElseThrow(() -> new ProductException(
                        ErrorCode.PRODUCT_NOT_FOUND, "Product not found", HttpStatus.NOT_FOUND));
        return enrichDetail(productMapper.toDetail(product));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_PRODUCTS, key = "#filter.hashCode() + '-' + #pageable")
    public PageResponse<ProductSummaryResponse> getProducts(ProductFilterRequest filter, Pageable pageable) {
        return queryProducts(ProductSpecification.withFilter(filter), pageable);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> searchProducts(String query, Pageable pageable) {
        ProductFilterRequest filter = new ProductFilterRequest();
        filter.setSearch(query);
        return getProducts(filter, pageable);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> getProductsByCategory(String categorySlug, Pageable pageable) {
        ProductFilterRequest filter = new ProductFilterRequest();
        filter.setCategorySlug(categorySlug);
        return getProducts(filter, pageable);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_FEATURED, key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort")
    public PageResponse<ProductSummaryResponse> getFeaturedProducts(Pageable pageable) {
        Page<Product> page = productRepository.findByFeaturedTrueAndActiveTrue(pageable);
        return mapPage(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_TRENDING, key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort")
    public PageResponse<ProductSummaryResponse> getTrendingProducts(Pageable pageable) {
        Page<Product> page = productRepository.findByTrendingTrueAndActiveTrue(pageable);
        return mapPage(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_BEST_SELLERS, key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort")
    public PageResponse<ProductSummaryResponse> getBestSellers(Pageable pageable) {
        Page<Product> page = productRepository.findByBestSellerTrueAndActiveTrue(pageable);
        return mapPage(page);
    }

    @Transactional(readOnly = true)
    public List<ProductSummaryResponse> getRelatedProducts(UUID productId, int limit) {
        Product product = findActiveProductEntity(productId);
        Pageable pageable = PageRequest.of(0, limit);
        return productRepository.findRelatedProducts(product.getCategory().getId(), productId, pageable).stream()
                .map(productMapper::toSummary)
                .toList();
    }

    private PageResponse<ProductSummaryResponse> queryProducts(Specification<Product> spec, Pageable pageable) {
        Page<Product> page = productRepository.findAll(spec, pageable);
        return mapPage(page);
    }

    private PageResponse<ProductSummaryResponse> mapPage(Page<Product> page) {
        List<ProductSummaryResponse> content = page.getContent().stream()
                .map(productMapper::toSummary)
                .toList();
        return PageResponse.<ProductSummaryResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    private ProductDetailResponse enrichDetail(ProductDetailResponse detail) {
        if (detail.getVariants() == null || detail.getInventory() == null) {
            return detail;
        }
        List<ProductVariantResponse> enriched = new ArrayList<>();
        for (ProductVariantResponse variant : detail.getVariants()) {
            int stock = detail.getInventory().stream()
                    .filter(inv -> variant.getId() != null && variant.getId().equals(inv.getVariantId()))
                    .mapToInt(inv -> inv.getQuantityAvailable() != null ? inv.getQuantityAvailable() : 0)
                    .sum();
            variant.setStockQuantity(stock);
            enriched.add(variant);
        }
        detail.setVariants(enriched);
        return detail;
    }

    private void applyImages(Product product, List<ProductImageRequest> images) {
        if (images == null || images.isEmpty()) {
            return;
        }
        for (ProductImageRequest imageRequest : images) {
            ProductImage image = productMapper.toImageEntity(imageRequest);
            image.setProduct(product);
            product.getImages().add(image);
        }
    }

    private void applyVariants(Product product, List<ProductVariantRequest> variants) {
        if (variants == null || variants.isEmpty()) {
            return;
        }
        for (ProductVariantRequest variantRequest : variants) {
            ProductVariant variant = productMapper.toVariantEntity(variantRequest);
            variant.setProduct(product);
            product.getVariants().add(variant);

            ProductInventory inventory = ProductInventory.builder()
                    .product(product)
                    .variant(variant)
                    .quantityAvailable(variantRequest.getStockQuantity())
                    .quantityReserved(0)
                    .warehouseSku(variantRequest.getSku())
                    .build();
            product.getInventoryRecords().add(inventory);
        }
    }

    private void syncProductInventory(Product product) {
        boolean hasVariantInventory = product.getInventoryRecords().stream()
                .anyMatch(inv -> inv.getVariant() != null);

        if (!hasVariantInventory) {
            product.getInventoryRecords().removeIf(inv -> inv.getVariant() == null);
            ProductInventory mainInventory = ProductInventory.builder()
                    .product(product)
                    .quantityAvailable(product.getStockQuantity())
                    .quantityReserved(0)
                    .warehouseSku(product.getSku())
                    .build();
            product.getInventoryRecords().add(mainInventory);
        } else {
            int totalStock = product.getInventoryRecords().stream()
                    .filter(inv -> inv.getVariant() != null)
                    .mapToInt(ProductInventory::getQuantityAvailable)
                    .sum();
            product.setStockQuantity(totalStock);
        }
    }

    private Category findActiveCategory(UUID categoryId) {
        return categoryRepository.findById(categoryId)
                .filter(Category::isActive)
                .orElseThrow(() -> new ProductException(
                        ErrorCode.CATEGORY_NOT_FOUND, "Category not found", HttpStatus.BAD_REQUEST));
    }

    private Product findActiveProductEntity(UUID id) {
        return productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ProductException(
                        ErrorCode.PRODUCT_NOT_FOUND, "Product not found", HttpStatus.NOT_FOUND));
    }

    private void validateUniqueSku(String sku, UUID excludeId) {
        boolean duplicate = excludeId == null
                ? productRepository.existsBySku(sku)
                : productRepository.existsBySkuAndIdNot(sku, excludeId);
        if (duplicate) {
            throw new ProductException(ErrorCode.DUPLICATE_SKU, "SKU already exists", HttpStatus.CONFLICT);
        }
    }

    private String resolveSlug(String requestedSlug, String title, UUID excludeId) {
        String slug = StringUtils.hasText(requestedSlug) ? SlugUtil.toSlug(requestedSlug) : SlugUtil.toSlug(title);
        if (!StringUtils.hasText(slug)) {
            throw new ProductException(ErrorCode.VALIDATION_ERROR, "Unable to generate slug", HttpStatus.BAD_REQUEST);
        }
        boolean duplicate = excludeId == null
                ? productRepository.existsBySlug(slug)
                : productRepository.existsBySlugAndIdNot(slug, excludeId);
        if (duplicate) {
            throw new ProductException(ErrorCode.DUPLICATE_SLUG, "Slug already exists", HttpStatus.CONFLICT);
        }
        return slug;
    }
}
