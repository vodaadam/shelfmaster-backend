package com.example.shelfmaster.repository;

import com.example.shelfmaster.models.Category;
import org.springframework.data.repository.CrudRepository;

public interface CategoryRepository extends CrudRepository<Category, Long> {
}
