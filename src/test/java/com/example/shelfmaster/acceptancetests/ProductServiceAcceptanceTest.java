package com.example.shelfmaster.acceptancetests;

import com.example.shelfmaster.controller.dto.ProductDto;
import com.example.shelfmaster.models.Category;
import com.example.shelfmaster.models.Product;
import com.example.shelfmaster.models.Stock;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.repository.ProductRepository;
import com.example.shelfmaster.repository.StockRepository;
import com.example.shelfmaster.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance test for ProductService – end-to-end scenario for creating product.
 */
@SpringBootTest
@Transactional
class ProductServiceAcceptanceTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void createProduct_withExistingCategoryAndStock_createsProductWithRelations() {
        Category category = new Category();
        category.setName("Garden tools");
        category = categoryRepository.save(category);

        Stock stock = new Stock();
        stock.setWarehouseSector("G-7");
        stock.setQuantity(3);
        stock = stockRepository.save(stock);

        ProductDto input = new ProductDto();
        input.setName("Trimmer 2000");
        input.setDescription("Test product");
        input.setCategoryIds(List.of(category.getId()));
        input.setStockIds(List.of(stock.getId()));

        ProductDto created = productService.create(input);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Trimmer 2000");
        assertThat(created.getCategoryIds()).containsExactly(category.getId());
        assertThat(created.getStockIds()).containsExactly(stock.getId());

        Product productInDb = productRepository.findById(created.getId()).orElseThrow();
        assertThat(productInDb.getCategories())
                .extracting(Category::getId)
                .containsExactly(category.getId());

        assertThat(productInDb.getStocks())
                .extracting(Stock::getId)
                .containsExactly(stock.getId());
    }

    @Test
    void updateProduct_changesNameAndStocksAndKeepsRelationsConsistent() {
        Category category = new Category();
        category.setName("Electro");
        category = categoryRepository.save(category);

        Stock stock1 = new Stock(null, "E-1", 5);
        Stock stock2 = new Stock(null, "E-2", 7);
        stock1 = stockRepository.save(stock1);
        stock2 = stockRepository.save(stock2);

        ProductDto toCreate = new ProductDto();
        toCreate.setName("Lamp 100");
        toCreate.setDescription("Old description");
        toCreate.setCategoryIds(List.of(category.getId()));
        toCreate.setStockIds(List.of(stock1.getId()));

        ProductDto created = productService.create(toCreate);

        ProductDto update = new ProductDto();
        update.setName("Lamp 200");
        update.setDescription("New description");
        update.setCategoryIds(List.of(category.getId()));
        update.setStockIds(List.of(stock2.getId()));

        ProductDto updated = productService.updateById(created.getId(), update);

        assertThat(updated.getName()).isEqualTo("Lamp 200");
        assertThat(updated.getDescription()).isEqualTo("New description");
        assertThat(updated.getStockIds()).containsExactly(stock2.getId());

        Product productInDb = productRepository.findById(created.getId()).orElseThrow();
        assertThat(productInDb.getStocks())
                .extracting(Stock::getId)
                .containsExactly(stock2.getId());
    }
}

