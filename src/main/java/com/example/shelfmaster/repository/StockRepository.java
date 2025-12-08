package com.example.shelfmaster.repository;

import com.example.shelfmaster.models.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StockRepository extends JpaRepository<Stock, UUID> {
    /**
     * Returns list of all unused stocks.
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
     * Finds if stock with given ID is assigned to any product except the one with given name.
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
