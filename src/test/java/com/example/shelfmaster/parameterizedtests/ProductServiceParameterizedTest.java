package com.example.shelfmaster.parameterizedtests;

import com.example.shelfmaster.controller.dto.ProductDto;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.repository.ProductRepository;
import com.example.shelfmaster.service.ProductService;
import com.example.shelfmaster.repository.StockRepository;
import com.example.shelfmaster.service.mapper.ProductMapper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.modelmapper.ModelMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class ProductServiceParameterizedTest {

    private ProductService createService() {
        ProductRepository productRepository = mock(ProductRepository.class);
        StockRepository stockRepository = mock(StockRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        ProductMapper mapper = new ProductMapper(new ModelMapper(), categoryRepository, stockRepository);
        return new ProductService(productRepository, stockRepository, categoryRepository, mapper);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void create_shouldFailForBlankName(String invalidName) {
        ProductService productService = createService();

        ProductDto dto = new ProductDto();
        dto.setName(invalidName);
        dto.setDescription("desc");
        dto.setCategoryIds(List.of()); // stejně to spadne dřív na name

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> productService.create(dto)
        );

        assertTrue(ex.getMessage().contains("Product name cannot be blank"));
    }
}

