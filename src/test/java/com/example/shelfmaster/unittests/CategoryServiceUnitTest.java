package com.example.shelfmaster.unittests;


import com.example.shelfmaster.controller.dto.CategoryDto;
import com.example.shelfmaster.models.Category;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.repository.ProductRepository;
import com.example.shelfmaster.service.CategoryService;
import com.example.shelfmaster.service.mapper.CategoryMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryServiceUnitTest {


    private CategoryRepository categoryRepository;
    private ProductRepository productRepository;
    private CategoryMapper categoryMapper;
    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryRepository = mock(CategoryRepository.class);
        productRepository = mock(ProductRepository.class);
        categoryMapper = new CategoryMapper(new ModelMapper(), productRepository);
        categoryService = new CategoryService(categoryRepository, categoryMapper, productRepository);
    }

    @Test
    void create_shouldPersistCategory_whenValidDto() {
        CategoryDto dto = new CategoryDto();
        dto.setName("Electronics");
        dto.setProductIds(Collections.emptyList());

        Category categoryEntity = new Category();
        categoryEntity.setId(UUID.randomUUID());
        categoryEntity.setName("Electronics");

        when(categoryRepository.existsByName("Electronics")).thenReturn(false);
        when(productRepository.findAllById(Collections.emptyList())).thenReturn(Collections.emptyList());
        when(categoryRepository.save(any(Category.class))).thenReturn(categoryEntity);

        CategoryDto result = categoryService.create(dto);

        assertNotNull(result.getId());
        assertEquals("Electronics", result.getName());
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void getById_shouldThrow_whenCategoryNotFound() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> categoryService.getById(id));
    }

    @Test
    void deleteById_shouldDelete_whenExists() {
        UUID id = UUID.randomUUID();
        Category cat = new Category();
        cat.setId(id);

        when(categoryRepository.findById(id)).thenReturn(Optional.of(cat));

        categoryService.deleteById(id);

        verify(categoryRepository).delete(cat);
    }

    @Test
    void updateById_shouldUpdateName() {
        UUID id = UUID.randomUUID();
        Category existing = new Category();
        existing.setId(id);
        existing.setName("Old");

        CategoryDto dto = new CategoryDto();
        dto.setName("New");
        dto.setProductIds(Collections.emptyList());

        when(categoryRepository.findById(id)).thenReturn(Optional.of(existing));
        when(productRepository.findAllById(Collections.emptyList())).thenReturn(Collections.emptyList());
        when(categoryRepository.existsByName("New")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoryDto result = categoryService.updateById(id, dto);

        assertEquals("New", result.getName());
    }
}

