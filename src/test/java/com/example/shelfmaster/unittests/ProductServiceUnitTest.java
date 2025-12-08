package com.example.shelfmaster.unittests;

import com.example.shelfmaster.controller.dto.ProductDto;
import com.example.shelfmaster.models.Category;
import com.example.shelfmaster.models.Product;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.repository.ProductRepository;
import com.example.shelfmaster.repository.StockRepository;
import com.example.shelfmaster.service.ProductService;
import com.example.shelfmaster.service.mapper.ProductMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceUnitTest {

    private ProductRepository productRepository;
    private StockRepository stockRepository;
    private CategoryRepository categoryRepository;
    private ProductMapper productMapper;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        stockRepository = mock(StockRepository.class);
        categoryRepository = mock(CategoryRepository.class);
        productMapper = new ProductMapper(new ModelMapper(), categoryRepository, stockRepository);
        productService = new ProductService(productRepository, stockRepository, categoryRepository, productMapper);
    }

    @Test
    void create_shouldPersist_whenValid() {
        UUID catId = UUID.randomUUID();
        ProductDto dto = new ProductDto();
        dto.setName("Trimmer 1000");
        dto.setDescription("desc");
        dto.setCategoryIds(List.of(catId));
        dto.setStockIds(Collections.emptyList());

        Category cat = new Category();
        cat.setId(catId);

        when(categoryRepository.findAllById(List.of(catId))).thenReturn(List.of(cat));
        when(productRepository.existsByName("Trimmer 1000")).thenReturn(false);
        when(stockRepository.existsById(any())).thenReturn(true);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(UUID.randomUUID());
            return p;
        });

        ProductDto result = productService.create(dto);

        assertNotNull(result.getId());
        assertEquals("Trimmer 1000", result.getName());
    }

    @Test
    void getById_shouldThrow_whenNotFound() {
        UUID id = UUID.randomUUID();
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> productService.getById(id));
    }

    @Test
    void findByCategoryId_shouldThrow_whenCategoryMissing() {
        UUID catId = UUID.randomUUID();
        when(categoryRepository.existsById(catId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> productService.findByCategoryId(catId));
    }
}
