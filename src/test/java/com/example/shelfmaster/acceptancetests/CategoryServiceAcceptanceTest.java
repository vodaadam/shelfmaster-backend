package com.example.shelfmaster.acceptancetests;

import com.example.shelfmaster.controller.dto.CategoryDto;
import com.example.shelfmaster.models.Category;
import com.example.shelfmaster.models.Product;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.repository.ProductRepository;
import com.example.shelfmaster.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance test for CategoryService – scenario for creating and updating category with products.
 */
@SpringBootTest
@Transactional
class CategoryServiceAcceptanceTest {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void createCategory_withExistingProducts_createsCategoryAndAssignsProducts() {
        // given – dva produkty v DB
        Product p1 = new Product();
        p1.setName("Hammer");
        p1.setDescription("For nails");
        p1 = productRepository.save(p1);

        Product p2 = new Product();
        p2.setName("Saw");
        p2.setDescription("For wood");
        p2 = productRepository.save(p2);

        CategoryDto input = new CategoryDto();
        input.setName("Tools");
        input.setProductIds(List.of(p1.getId(), p2.getId()));

        // when
        CategoryDto created = categoryService.create(input);

        // then
        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Tools");
        assertThat(created.getProductIds())
                .containsExactlyInAnyOrder(p1.getId(), p2.getId());

        Category categoryInDb = categoryRepository.findById(created.getId()).orElseThrow();
        assertThat(categoryInDb.getProducts())
                .extracting(Product::getId)
                .containsExactlyInAnyOrder(p1.getId(), p2.getId());
    }

    @Test
    void updateCategory_syncsProductsAccordingToDto() {
        // given – kategorie se dvěma produkty
        Product p1 = new Product();
        p1.setName("Drill");
        p1.setDescription("Old");
        p1 = productRepository.save(p1);

        Product p2 = new Product();
        p2.setName("Screwdriver");
        p2.setDescription("Old");
        p2 = productRepository.save(p2);

        Category category = new Category();
        category.setName("Electro tools");
        category.setProducts(List.of(p1, p2));
        category = categoryRepository.save(category);

        // and – třetí produkt, který přidáme při update
        Product p3 = new Product();
        p3.setName("Multimeter");
        p3.setDescription("Measure");
        p3 = productRepository.save(p3);

        CategoryDto update = new CategoryDto();
        update.setName("Electro tools updated");
        // po updatu chci jen p2 a p3
        update.setProductIds(List.of(p2.getId(), p3.getId()));

        // when
        CategoryDto updated = categoryService.updateById(category.getId(), update);

        // then
        assertThat(updated.getName()).isEqualTo("Electro tools updated");
        assertThat(updated.getProductIds())
                .containsExactlyInAnyOrder(p2.getId(), p3.getId());

        Category categoryInDb = categoryRepository.findById(category.getId()).orElseThrow();
        assertThat(categoryInDb.getProducts())
                .extracting(Product::getId)
                .containsExactlyInAnyOrder(p2.getId(), p3.getId());
    }
}
