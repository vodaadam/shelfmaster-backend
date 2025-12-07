package com.example.shelfmaster.repository;

import com.example.shelfmaster.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {
    boolean existsByName(String name);

    /**
     * Returns all categories that have at least one product with stock quantity >= minQuantity.
     *
     * @param minQuantity minimum stock quantity (inclusive) that a product must have
     * @return list of categories matching the condition
     */
    @Query("""
           SELECT DISTINCT c
           FROM Category c
           JOIN c.products p
           JOIN p.stock s
           WHERE s.quantity >= :minQuantity
           """)
    List<Category> findCategoriesWithProductsHavingStockAtLeast(int minQuantity);
}
