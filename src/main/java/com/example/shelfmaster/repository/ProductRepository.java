package com.example.shelfmaster.repository;

import com.example.shelfmaster.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * JPA repository for {@link Product} entities.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    /**
     * Checks if a product with given name exists.
     *
     * @param name product name
     * @return true if a product with this name exists
     */
    boolean existsByName(String name);

    /**
     * Finds products belonging to a category by its ID.
     *
     * @param categoryId category UUID
     * @return list of products in given category
     */
    List<Product> findByCategories_Id(UUID categoryId);

    /**
     * Checks if a product is assigned to a specific category.
     *
     * @param productId  product UUID
     * @param categoryId category UUID
     * @return true if product is in this category
     */
    boolean existsByIdAndCategories_Id(UUID productId, UUID categoryId);

    /**
     * Checks if a product is assigned to a specific stock.
     *
     * @param productId product UUID
     * @param stockId   stock UUID
     * @return true if product is linked to this stock
     */
    boolean existsByIdAndStocks_Id(UUID productId, UUID stockId);
}
