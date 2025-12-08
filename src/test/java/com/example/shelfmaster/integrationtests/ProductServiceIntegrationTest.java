package com.example.shelfmaster.integrationtests;

import com.example.shelfmaster.controller.dto.CategoryDto;
import com.example.shelfmaster.controller.dto.ProductDto;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.service.CategoryService;
import com.example.shelfmaster.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ProductServiceIntegrationTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void createProductWithCategory_shouldWork() {
        CategoryDto cat = new CategoryDto();
        cat.setName("Garden");
        cat.setProductIds(List.of());
        CategoryDto createdCat = categoryService.create(cat);

        ProductDto dto = new ProductDto();
        dto.setName("Lawnmower");
        dto.setDescription("Electric");
        dto.setCategoryIds(List.of(createdCat.getId()));
        dto.setStockIds(List.of());

        ProductDto createdProduct = productService.create(dto);

        assertNotNull(createdProduct.getId());
        assertEquals("Lawnmower", createdProduct.getName());
    }
}

