package com.example.shelfmaster.service;

import com.example.shelfmaster.controller.dto.CategoryDto;
import com.example.shelfmaster.models.Category;
import com.example.shelfmaster.models.Product;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.repository.ProductRepository;
import com.example.shelfmaster.service.mapper.CategoryMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryService implements CrudService<CategoryDto, UUID> {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public CategoryDto create(CategoryDto categoryDto) {
        if (categoryDto == null) {
            throw new IllegalArgumentException(
                    "CategoryDto cannot be null."
            );
        }
        log.info("Creating category with name '{}'", categoryDto.getName());

        validateCategoryDto(categoryDto);
        validateProductIds(categoryDto.getProductIds());

        if (categoryRepository.existsByName(categoryDto.getName())) {
            throw new IllegalArgumentException(
                    "Category with name " + categoryDto.getName() + " already exists"
            );
        }
        Category category = categoryMapper.convertToEntity(categoryDto);
        return categoryMapper.convertToDto(categoryRepository.save(category));
    }

    private void validateProductIds(List<UUID> productIds) {
        if(productIds == null || productIds.isEmpty())
            return;

        long distinctCount = productIds.stream().distinct().count();
        if (distinctCount != productIds.size()) {
            throw new IllegalArgumentException("Category cannot contain the same product more than once");
        }

        List<Product> products = productRepository.findAllById(productIds);
        if (products.size() != distinctCount) {
            throw new EntityNotFoundException("One or more products were not found.");
        }

    }

    private void validateCategoryDto(CategoryDto categoryDto) {
        if (categoryDto.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Category name cannot be blank"
            );
        }

        if (categoryDto.getName().length() > 255) {
            throw new IllegalArgumentException(
                    "Category name cannot be longer than 255 characters"
            );
        }
    }

    @Override
    public CategoryDto getById(UUID id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new
                EntityNotFoundException(
                "Category with id " + id + " not found"
        ));
        return categoryMapper.convertToDto(category);
    }

    @Override
    public List<CategoryDto> getAll() {
        List<Category> categories = categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
        return categoryMapper.convertManyToDto(categories);
    }

    @Override
    @Transactional
    public CategoryDto updateById(UUID id, CategoryDto categoryDto) {
        log.info("Updating category with ID '{}'", id);
        if (categoryDto == null) {
            throw new IllegalArgumentException(
                    "CategoryDto cannot be null."
            );
        }

        validateCategoryDto(categoryDto);
        validateProductIds(categoryDto.getProductIds());
        Category category = categoryRepository.findById(id).orElseThrow(() -> new
                EntityNotFoundException(
                "Category with id " + id + " not found"
        ));

        if (categoryRepository.existsByName(categoryDto.getName()) && !category.getName().equals(categoryDto.getName())) {
            throw new IllegalArgumentException(
                    "Category with name '" + category.getName() + "' already exists"
            );
        }

        compareDtoAndEntityProducts(category, categoryDto);

        categoryMapper.updateEntityFromDto(categoryDto, category);
        return categoryMapper.convertToDto(categoryRepository.save(category));

    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        log.info("Deleting category with ID '{}'", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Category not found with id: " + id
                ));
        categoryRepository.delete(category);
    }


    /**
     * Vrátí kategorie, ve kterých je součet stocků všech produktů
     * větší než zadaná hodnota.
     *
     * @param minTotalStock minimální celkový stock přes všechny produkty v kategorii
     * @return seznam kategorií jako {@link CategoryDto}
     */
    @Transactional(readOnly = true)
    public List<CategoryDto> getCategoriesWithTotalStockGreaterThan(long minTotalStock) {
        log.info("Finding categories with total stock greater than {}", minTotalStock);
        return categoryMapper.convertManyToDto(
                categoryRepository.findCategoriesWithTotalStockGreaterThan(minTotalStock)
        );
    }

    private void compareDtoAndEntityProducts(Category category, CategoryDto categoryDto) {
        List<UUID> dtoIds = (categoryDto.getProductIds() == null)
                ? List.of()
                : categoryDto.getProductIds();

        List<UUID> currentIds = category.getProducts().stream()
                .map(Product::getId)
                .toList();

        Set<UUID> dtoSet = new HashSet<>(dtoIds);
        Set<UUID> currentSet = new HashSet<>(currentIds);

        Set<UUID> toRemove = new HashSet<>(currentSet);
        toRemove.removeAll(dtoSet);

        Set<UUID> toAdd = new HashSet<>(dtoSet);
        toAdd.removeAll(currentSet);

        detachCategoryFromProducts(category.getId(), toRemove);
        attachCategoryToProducts(category, toAdd);
    }

    private void detachCategoryFromProducts(UUID categoryId, Set<UUID> productIdsToRemove) {
        if (productIdsToRemove == null || productIdsToRemove.isEmpty()) {
            return;
        }

        List<Product> products = productRepository.findAllById(productIdsToRemove);

        for (Product product : products) {
            product.getCategories().removeIf(c -> c.getId().equals(categoryId));
        }

        productRepository.saveAll(products);
    }

    private void attachCategoryToProducts(Category category, Set<UUID> productIdsToAdd) {
        if (productIdsToAdd == null || productIdsToAdd.isEmpty()) {
            return;
        }

        List<Product> products = productRepository.findAllById(productIdsToAdd);

        for (Product product : products) {
            product.getCategories().add(category);
        }

        productRepository.saveAll(products);
    }
}
