package com.example.shelfmaster.controller;

import com.example.shelfmaster.controller.dto.ProductDto;
import com.example.shelfmaster.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing products.
 * Provides CRUD operations for the Product entity
 * and method for retrieving products by category ID.
 */
@RestController
@RequestMapping("/products")
@AllArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * Retrieves a list of all products.
     *
     * @return list of all {@link ProductDto} stored in the database
     */
    @Operation(summary = "Retrieve all products", description = "Returns a list of all stored products")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of products")
    @GetMapping
    public List<ProductDto> getAll() {
        return productService.getAll();
    }

    /**
     * Retrieves a product by its ID.
     *
     * @param id UUID of the product to retrieve
     * @return {@link ProductDto} with the given ID
     */
    @Operation(summary = "Retrieve product by ID", description = "Fetch a single product by its unique ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the product"),
            @ApiResponse(responseCode = "404", description = "Product with the given ID not found")
    })
    @GetMapping("/{id}")
    public ProductDto getById(@PathVariable("id") UUID id) {
        return productService.getById(id);
    }

    /**
     * Creates a new product.
     *
     * @param productDto DTO containing data for the new product
     * @return created {@link ProductDto} with an assigned ID
     */
    @Operation(summary = "Create a new product", description = "Adds a new product to the database")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Product successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto create(@Valid @RequestBody ProductDto productDto) {
        return productService.create(productDto);
    }

    /**
     * Updates an existing product by ID.
     *
     * @param id         UUID of the product to update
     * @param productDto DTO containing updated product data
     * @return updated {@link ProductDto}
     */
    @Operation(summary = "Update an existing product", description = "Updates the details of an existing product by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Product with the given ID not found")
    })
    @PutMapping("/{id}")
    public ProductDto updateById(
            @PathVariable("id") UUID id,
            @Valid @RequestBody ProductDto productDto) {
        return productService.updateById(id, productDto);
    }

    /**
     * Deletes a product by its ID.
     *
     * @param id UUID of the product to delete
     */
    @Operation(summary = "Delete a product", description = "Deletes a product from the database by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Product successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Product with the given ID not found")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") UUID id) {
        productService.deleteById(id);
    }

    /**
     * Retrieves all products that belong to a specific category.
     *
     * @param categoryId UUID of the category whose products should be retrieved
     * @return list of {@link ProductDto} belonging to the given category
     */
    @Operation(
            summary = "Retrieve products by category",
            description = "Returns a list of products associated with a specific category ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of products"),
            @ApiResponse(responseCode = "404", description = "No products found for the given ID")
    })
    @GetMapping("/by-category/{category-id}")
    public List<ProductDto> getProductsByCategoryId(
            @PathVariable("category-id") UUID categoryId) {
        return productService.findByCategoryId(categoryId);
    }

    /**
     * Adds an existing category to an existing product.
     *
     * @param productId  UUID of the product to which the category will be added
     * @param categoryId UUID of the category to add to the product
     */
    @Operation(
            summary = "Add category to product",
            description = "Adds an existing category to an existing product"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Category successfully added to product"),
            @ApiResponse(responseCode = "400", description = "Category is already assigned to the product or invalid input"),
            @ApiResponse(responseCode = "404", description = "Product or category not found")
    })
    @PostMapping("/{productId}/categories/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addCategory(@PathVariable("productId") UUID productId,
                            @PathVariable("categoryId") UUID categoryId) {
        productService.addCategory(productId, categoryId);
    }

    /**
     * Adds an existing stock record to an existing product.
     *
     * @param productId UUID of the product to which the stock will be added
     * @param stockId   UUID of the stock record to add to the product
     */
    @Operation(
            summary = "Add stock to product",
            description = "Adds an existing stock record to an existing product"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Stock successfully added to product"),
            @ApiResponse(responseCode = "400", description = "Stock is already assigned to the product or invalid input"),
            @ApiResponse(responseCode = "404", description = "Product or stock not found")
    })
    @PostMapping("/{productId}/stocks/{stockId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addStock(@PathVariable("productId") UUID productId,
                         @PathVariable("stockId") UUID stockId) {
        productService.addStock(productId, stockId);
    }
}
