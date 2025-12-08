package com.example.shelfmaster.repository;

import com.example.shelfmaster.models.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * JPA repository for {@link Stock} entities.
 */
@Repository
public interface StockRepository extends JpaRepository<Stock, UUID> {

    /**
     * Finds all stocks not assigned to any product.
     *
     * @return list of unused stocks
     */
    @Query("""
           SELECT s FROM Stock s
           WHERE NOT EXISTS (
               SELECT p FROM Product p
               JOIN p.stocks ps
               WHERE ps.id = s.id
           )
           """)
    List<Stock> findAllUnusedStocks();

    /**
     * Checks if a stock is used by any product except the given one.
     *
     * @param stockId     stock UUID
     * @param productName product name to exclude, nullable
     * @return true if stock is used by another product
     */
    @Query("""
       SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END
       FROM Product p
           JOIN p.stocks s
       WHERE s.id = :stockId
         AND (:productName IS NULL OR p.name <> :productName)
       """)
    boolean isStockIdUsed(@Param("stockId") UUID stockId,
                          @Param("productName") String productName);
}
