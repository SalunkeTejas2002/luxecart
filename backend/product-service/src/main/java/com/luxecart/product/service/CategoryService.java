package com.luxecart.product.service;

import com.luxecart.product.dto.response.CategoryResponse;
import com.luxecart.product.exception.ErrorCode;
import com.luxecart.product.exception.ProductException;
import com.luxecart.product.mapper.ProductMapper;
import com.luxecart.product.repository.CategoryRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(productMapper::toCategoryResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryBySlug(String slug) {
        return categoryRepository.findBySlugAndActiveTrue(slug)
                .map(productMapper::toCategoryResponse)
                .orElseThrow(() -> new ProductException(
                        ErrorCode.CATEGORY_NOT_FOUND, "Category not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(UUID id) {
        return categoryRepository.findById(id)
                .filter(category -> category.isActive())
                .map(productMapper::toCategoryResponse)
                .orElseThrow(() -> new ProductException(
                        ErrorCode.CATEGORY_NOT_FOUND, "Category not found", HttpStatus.NOT_FOUND));
    }
}
