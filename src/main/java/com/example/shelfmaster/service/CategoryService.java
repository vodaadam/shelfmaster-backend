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

/**
 * Service for CRUD operations on categories.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryService implements CrudService<CategoryDto, UUID> {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ProductRepository productRepository;

    /**
     * Creates a new category.
     *
     * @param categoryDto input category data
     * @return created category DTO
     * @throws IllegalArgumentException if name invalid or already exists
     * @throws EntityNotFoundException  if some products do not exist
     */
    @Override
    @Transactional
    public CategoryDto create(CategoryDto categoryDto) {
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

    /**
     * Validates product IDs assigned to category.
     *
     * @param productIds list of product IDs
     * @throws IllegalArgumentException if duplicated product IDs
     * @throws EntityNotFoundException  if some products do not exist
     */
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

    /**
     * Validates basic category DTO fields.
     *
     * @param categoryDto category data to validate
     * @throws IllegalArgumentException if name blank or too long
     */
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

    /**
     * Finds category by ID.
     *
     * @param id category ID
     * @return found category DTO
     * @throws EntityNotFoundException if category not found
     */
    @Override
    public CategoryDto getById(UUID id) {
        log.info("Getting category with id '{}'", id);
        Category category = categoryRepository.findById(id).orElseThrow(() -> new
                EntityNotFoundException(
                "Category with id " + id + " not found"
        ));
        return categoryMapper.convertToDto(category);
    }

    /**
     * Returns all categories sorted by name.
     *
     * @return list of category DTOs
     */
    @Override
    public List<CategoryDto> getAll() {
        log.info("Getting all stocks");
        List<Category> categories = categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
        return categoryMapper.convertManyToDto(categories);
    }

    /**
     * Updates category by ID.
     *
     * @param id          category ID
     * @param categoryDto new category data
     * @return updated category DTO
     * @throws IllegalArgumentException if name invalid or already used
     * @throws EntityNotFoundException  if category or products not found
     */
    @Override
    @Transactional
    public CategoryDto updateById(UUID id, CategoryDto categoryDto) {
        log.info("Updating category with ID '{}'", id);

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

    /**
     * Deletes category by ID.
     *
     * @param id category ID
     * @throws EntityNotFoundException if category not found
     */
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
     * Finds categories with total stock greater than value.
     *
     * @param minTotalStock minimal total stock sum
     * @return list of matching category DTOs
     */
    @Transactional(readOnly = true)
    public List<CategoryDto> getCategoriesWithTotalStockGreaterThan(long minTotalStock) {
        log.info("Finding categories with total stock greater than {}", minTotalStock);
        return categoryMapper.convertManyToDto(
                categoryRepository.findCategoriesWithTotalStockGreaterThan(minTotalStock)
        );
    }

    /**
     * Syncs products between DTO and entity.
     *
     * @param category   current category entity
     * @param categoryDto category DTO with product IDs
     */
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

    /**
     * Removes category from given products.
     *
     * @param categoryId        category ID
     * @param productIdsToRemove product IDs to detach
     */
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

    /**
     * Adds category to given products.
     *
     * @param category       category entity
     * @param productIdsToAdd product IDs to attach
     */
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
