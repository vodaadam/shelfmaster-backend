package com.example.shelfmaster.service;

import com.example.shelfmaster.controller.dto.ProductDto;
import com.example.shelfmaster.models.Category;
import com.example.shelfmaster.models.Product;
import com.example.shelfmaster.repository.CategoryRepository;
import com.example.shelfmaster.repository.ProductRepository;
import com.example.shelfmaster.repository.StockRepository;
import com.example.shelfmaster.service.mapper.ProductMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Service for CRUD operations on products.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService implements CrudService<ProductDto, UUID> {

    private final ProductRepository productRepository;
    private final StockRepository stockRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    /**
     * Creates a new product.
     *
     * @param productDto input product data
     * @return created product DTO
     * @throws IllegalArgumentException if data invalid or name exists
     * @throws EntityNotFoundException  if categories or stocks not found
     */
    @Override
    @Transactional
    public ProductDto create(ProductDto productDto) {
        log.info("Creating product with name '{}'", productDto.getName());

        validateProductDto(productDto);
        validateCategoryIds(productDto);
        validateStockIds(productDto);

        if (productRepository.existsByName(productDto.getName()))
            throw new IllegalArgumentException(
                    "Product with name " + productDto.getName() + " already exists"
            );

        Product product = productMapper.convertToEntity(productDto);
        return productMapper.convertToDto(productRepository.save(product));
    }

    /**
     * Validates basic product fields.
     *
     * @param productDto product data to validate
     * @throws IllegalArgumentException if name/description invalid
     */
    private void validateProductDto(ProductDto productDto) {
        if (productDto.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Product name cannot be blank"
            );
        }

        if (productDto.getName().length() > 255) {
            throw new IllegalArgumentException(
                    "Product name cannot be longer than 255 characters"
            );
        }
        if (productDto.getDescription() != null) {
            if (productDto.getDescription().length() > 1023) {
                throw new IllegalArgumentException(
                        "Product description cannot be longer than 1023 characters"
                );
            }
        }
    }

    /**
     * Validates category IDs for product.
     *
     * @param productDto product DTO with category IDs
     * @throws IllegalArgumentException if empty or duplicated IDs
     * @throws EntityNotFoundException  if categories not found
     */
    private void validateCategoryIds(ProductDto productDto) {
        List<UUID> categoryIds = productDto.getCategoryIds();
        if (categoryIds == null || categoryIds.isEmpty()) {
            throw new IllegalArgumentException("Category ids cannot be null or empty.");
        }

        long distinctCount = categoryIds.stream().distinct().count();
        if (distinctCount != categoryIds.size()) {
            throw new IllegalArgumentException("Product cannot be more times in one category.");
        }

        List<Category> categories = categoryRepository.findAllById(categoryIds);
        if (categories.size() != distinctCount) {
            throw new EntityNotFoundException("One or more categories were not found.");
        }
    }

    /**
     * Validates stock IDs for product.
     *
     * @param productDto product DTO with stock IDs
     * @throws IllegalArgumentException if duplicated or already used stocks
     * @throws EntityNotFoundException  if some stocks do not exist
     */
    private void validateStockIds(ProductDto productDto) {
        List<UUID> stockIds = productDto.getStockIds();

        if (stockIds == null || stockIds.isEmpty()) {
            return;
        }

        stockIds.forEach(id -> {
            if (!stockRepository.existsById(id)) {
                throw new EntityNotFoundException("Stock not found with id: " + id);
            }
        });

        if (stockIds.stream().distinct().count() != stockIds.size()) {
            throw new IllegalArgumentException("Product cannot have the same stock more than once.");
        }

        if (stockIds.stream().anyMatch(stockId -> stockRepository.isStockIdUsed(stockId, productDto.getName()))) {
            throw new IllegalArgumentException("One or more stocks are already assigned to another product.");
        }
    }

    /**
     * Finds product by ID.
     *
     * @param id product ID
     * @return found product DTO
     * @throws EntityNotFoundException if product not found
     */
    @Override
    public ProductDto getById(UUID id) {
        log.info("Getting product with id '{}'", id);
        Product product = productRepository.findById(id).orElseThrow(() -> new
                EntityNotFoundException(
                "Product with id " + id + " not found"
        ));
        return productMapper.convertToDto(product);
    }

    /**
     * Returns all products sorted by name.
     *
     * @return list of product DTOs
     */
    @Override
    public List<ProductDto> getAll() {
        log.info("Getting all stocks");
        List<Product> products = productRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
        return productMapper.convertManyToDto(products);
    }

    /**
     * Updates product by ID.
     *
     * @param id         product ID
     * @param productDto new product data
     * @return updated product DTO
     * @throws IllegalArgumentException if data invalid or name exists
     * @throws EntityNotFoundException  if product/categories/stocks not found
     */
    @Override
    @Transactional
    public ProductDto updateById(UUID id, ProductDto productDto) {
        log.info("Updating product with ID '{}'", id);

        validateProductDto(productDto);
        validateCategoryIds(productDto);
        validateStockIds(productDto);

        Product product = productRepository.findById(id).orElseThrow(() -> new
                EntityNotFoundException(
                "Product with id " + id + " not found"
        ));
        if (productRepository.existsByName(productDto.getName()) && !product.getName().equals(productDto.getName())) {
            throw new IllegalArgumentException(
                    "Product with name '" + productDto.getName() + "' already exists"
            );
        }
        productMapper.updateEntityFromDto(productDto, product);
        return productMapper.convertToDto(productRepository.save(product));
    }

    /**
     * Deletes product by ID.
     *
     * @param id product ID
     * @throws EntityNotFoundException if product not found
     */
    @Override
    @Transactional
    public void deleteById(UUID id) {
        log.info("Deleting product with ID '{}'", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Product not found with id: " + id
                ));
        productRepository.delete(product);
    }

    /**
     * Finds products by category ID.
     *
     * @param categoryId category ID
     * @return list of product DTOs in category
     * @throws EntityNotFoundException if category not found
     */
    public List<ProductDto> findByCategoryId(UUID categoryId) {
        log.info("Finding products for category ID '{}'", categoryId);
        if (!categoryRepository.existsById(categoryId)) {
            throw new EntityNotFoundException("Category not found with id: " + categoryId);
        }
        List<Product> products = productRepository.findByCategories_Id(categoryId);
        return productMapper.convertManyToDto(products);
    }
}
