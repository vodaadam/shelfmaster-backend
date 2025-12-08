package com.example.shelfmaster.integrationtests;

import com.example.shelfmaster.controller.dto.CategoryDto;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CategoryServiceIntegrationTest {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void createAndGetAll_shouldWorkWithRealDatabase() {
        CategoryDto dto = new CategoryDto();
        dto.setName("Sports");
        dto.setProductIds(Collections.emptyList());

        CategoryDto created = categoryService.create(dto);

        assertNotNull(created.getId());
        assertEquals("Sports", created.getName());

        List<CategoryDto> all = categoryService.getAll();
        assertTrue(all.stream().anyMatch(c -> "Sports".equals(c.getName())));
    }

    @Test
    void getCategoriesWithTotalStockGreaterThan_shouldReturnList() {
        List<CategoryDto> result = categoryService.getCategoriesWithTotalStockGreaterThan(0L);
        assertNotNull(result);
    }
}

