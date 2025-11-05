package com.example.shelfmaster.repository;

import com.example.shelfmaster.models.Product;
import org.springframework.data.repository.CrudRepository;

public interface ProductRepository extends CrudRepository<Product, Long> {
}
