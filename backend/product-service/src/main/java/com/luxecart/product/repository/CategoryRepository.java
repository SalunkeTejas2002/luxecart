package com.luxecart.product.repository;

import com.luxecart.product.entity.Category;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Optional<Category> findBySlugAndActiveTrue(String slug);

    List<Category> findByActiveTrueOrderByNameAsc();

    boolean existsBySlug(String slug);
}
