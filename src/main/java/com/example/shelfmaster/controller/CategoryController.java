package com.example.shelfmaster.controller;

import com.example.shelfmaster.service.CategoryService;
import com.example.shelfmaster.controller.dto.CategoryDto;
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
 * REST controller for managing categories.
 * Provides CRUD operations for the Category entity.
 */
@RestController
@RequestMapping("/categories")
@AllArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Retrieves a list of all categories.
     *
     * @return list of all {@link CategoryDto} stored in the database
     */
    @Operation(summary = "Retrieve all categories", description = "Returns a list of all stored categories")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of categories")
    @GetMapping
    public List<CategoryDto> getAll() {
        return categoryService.getAll();
    }

    /**
     * Retrieves a category by its ID.
     *
     * @param id UUID of the category to retrieve
     * @return {@link CategoryDto} with the given ID
     */
    @Operation(summary = "Retrieve category by ID", description = "Fetch a single category by its unique ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the category"),
            @ApiResponse(responseCode = "404", description = "Category with the given ID not found")
    })
    @GetMapping("/{id}")
    public CategoryDto getById(@PathVariable("id") UUID id) {
        return categoryService.getById(id);
    }

    /**
     * Creates a new category.
     *
     * @param categoryDto DTO containing data for the new category
     * @return created {@link CategoryDto} with an assigned ID
     */
    @Operation(summary = "Create a new category", description = "Adds a new category to the database")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Category successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDto create(@Valid @RequestBody CategoryDto categoryDto) {
        return categoryService.create(categoryDto);
    }


    /**
     * Updates an existing category by ID.
     *
     * @param id UUID of the category to update
     * @param categoryDto DTO containing updated category data
     * @return updated {@link CategoryDto}
     */
    @Operation(summary = "Update an existing category", description = "Updates the details of an existing category by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Category successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Category with the given ID not found")
    })
    @PutMapping("/{id}")
    public CategoryDto updateById(
            @PathVariable("id") UUID id,
            @Valid @RequestBody CategoryDto categoryDto) {
        return categoryService.updateById(id, categoryDto);
    }

    /**
     * Deletes a category by its ID.
     *
     * @param id UUID of the category to delete
     */
    @Operation(summary = "Delete a category", description = "Deletes a category from the database by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Category successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Category with the given ID not found")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") UUID id) {
        categoryService.deleteById(id);
    }

    /**
     * Adds an existing product to an existing category.
     *
     * @param categoryId UUID of the category to which the product will be added
     * @param productId  UUID of the product to add to the category
     */
    @Operation(
            summary = "Add product to category",
            description = "Adds an existing product to an existing category"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Product successfully added to category"),
            @ApiResponse(responseCode = "400", description = "Product is already in the category or invalid input"),
            @ApiResponse(responseCode = "404", description = "Category or product not found")
    })
    @PostMapping("/{categoryId}/products/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addProduct(@PathVariable("categoryId") UUID categoryId,
                           @PathVariable("productId") UUID productId) {
        categoryService.addProductToCategory(categoryId, productId);
    }

    /**
     * Retrieves categories where the total stock of all products
     * in the category is greater than the specified minimum value.
     *
     * @param minTotalStock minimal required total stock for a category
     * @return list of {@link CategoryDto} that satisfy the condition
     */
    @Operation(
            summary = "Find categories by total stock of their products",
            description = "Returns categories where the sum of stock quantities of all products in the category is greater than the given value"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of categories")
    })
    @GetMapping("/by-total-stock")
    public List<CategoryDto> getCategoriesByTotalStock(
            @RequestParam("minTotalStock") long minTotalStock) {
        return categoryService.getCategoriesWithTotalStockGreaterThan(minTotalStock);
    }
}
