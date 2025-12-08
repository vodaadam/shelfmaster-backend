package com.example.shelfmaster.repository;

import com.example.shelfmaster.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * JPA repository for {@link Category} entities.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    /**
     * Checks if a category with given name exists.
     *
     * @param name category name
     * @return true if a category with this name exists
     */
    boolean existsByName(String name);

    /**
     * Checks if a category contains a specific product.
     *
     * @param categoryId category UUID
     * @param productId  product UUID
     * @return true if category contains this product
     */
    boolean existsByIdAndProducts_Id(UUID categoryId, UUID productId);

    /**
     * Finds categories whose total stock over all products exceeds a value.
     *
     * @param minTotalStock minimal total quantity
     * @return list of matching categories
     */
    @Query("""
            SELECT c
            FROM Category c
                JOIN c.products p
                JOIN p.stocks s
            GROUP BY c.id, c.name
            HAVING SUM(s.quantity) > :minTotalStock
           """)
    List<Category> findCategoriesWithTotalStockGreaterThan(
            @Param("minTotalStock") long minTotalStock
    );
}
