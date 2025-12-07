package com.example.shelfmaster.repository;

import com.example.shelfmaster.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    boolean existsByName(String name);
    List<Product> findByCategories_Id(UUID categoryId);
    boolean existsByIdAndCategories_Id(UUID productId, UUID categoryId);
    boolean existsByIdAndStocks_Id(UUID productId, UUID stockId);
}
