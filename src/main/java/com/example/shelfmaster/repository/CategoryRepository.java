package com.example.shelfmaster.repository;

import com.example.shelfmaster.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {
    boolean existsByName(String name);

    boolean existsByIdAndProducts_Id(UUID categoryId, UUID productId);

    /**
     * Najde kategorie, pro které je součet množství (quantity)
     * všech stocků všech produktů v kategorii větší než daná hodnota.
     *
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
