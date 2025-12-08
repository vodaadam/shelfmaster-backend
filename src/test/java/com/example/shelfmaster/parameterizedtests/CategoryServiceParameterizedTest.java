package com.example.shelfmaster.parameterizedtests;

import com.example.shelfmaster.controller.dto.CategoryDto;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.repository.ProductRepository;
import com.example.shelfmaster.service.CategoryService;
import com.example.shelfmaster.service.mapper.CategoryMapper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.modelmapper.ModelMapper;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class CategoryServiceParameterizedTest {

    private CategoryService createService() {
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);
        CategoryMapper mapper = new CategoryMapper(new ModelMapper(), productRepository);
        return new CategoryService(categoryRepository, mapper, productRepository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void create_shouldFailForBlankName(String invalidName) {
        CategoryService categoryService = createService();

        CategoryDto dto = new CategoryDto();
        dto.setName(invalidName);
        dto.setProductIds(Collections.emptyList());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.create(dto)
        );

        assertTrue(ex.getMessage().contains("Category name cannot be blank"));
    }
}

