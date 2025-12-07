package com.example.shelfmaster.controller;

import com.example.shelfmaster.controller.dto.StockDto;
import com.example.shelfmaster.service.StockService;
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
 * REST controller for managing stock entities.
 * Provides CRUD operations for the Stock entity.
 */
@RestController
@RequestMapping("/stocks")
@AllArgsConstructor
public class StockController {

    private final StockService stockService;

    /**
     * Retrieves a list of all stock records.
     *
     * @return list of all {@link StockDto} stored in the database
     */
    @Operation(summary = "Retrieve all stock records", description = "Returns a list of all stored stock records")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of stock records")
    @GetMapping
    public List<StockDto> getAll() {
        return stockService.getAll();
    }

    /**
     * Retrieves a stock record by its ID.
     *
     * @param id UUID of the stock record to retrieve
     * @return {@link StockDto} with the given ID
     */
    @Operation(summary = "Retrieve stock by ID", description = "Fetch a single stock record by its unique ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the stock record"),
            @ApiResponse(responseCode = "404", description = "Stock record with the given ID not found")
    })
    @GetMapping("/{id}")
    public StockDto getById(@PathVariable("id") UUID id) {
        return stockService.getById(id);
    }

    /**
     * Creates a new stock record.
     *
     * @param stockDto DTO containing data for the new stock record
     * @return created {@link StockDto} with an assigned ID
     */
    @Operation(summary = "Create a new stock record", description = "Adds a new stock record to the database")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Stock record successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StockDto create(@Valid @RequestBody StockDto stockDto) {
        return stockService.create(stockDto);
    }

    /**
     * Updates an existing stock record by ID.
     *
     * @param id       UUID of the stock record to update
     * @param stockDto DTO containing updated stock data
     * @return updated {@link StockDto}
     */
    @Operation(summary = "Update an existing stock record", description = "Updates the details of an existing stock record by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stock record successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Stock record with the given ID not found")
    })
    @PutMapping("/{id}")
    public StockDto updateById(
            @PathVariable("id") UUID id,
            @Valid @RequestBody StockDto stockDto) {
        return stockService.updateById(id, stockDto);
    }

    /**
     * Deletes a stock record by its ID.
     *
     * @param id UUID of the stock record to delete
     */
    @Operation(summary = "Delete a stock record", description = "Deletes a stock record from the database by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Stock record successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Stock record with the given ID not found")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") UUID id) {
        stockService.deleteById(id);
    }

    /**
     * Retrieves all stock records that are not assigned to any product.
     *
     * @return list of unused {@link StockDto}
     */
    @Operation(summary = "Retrieve unused stock records", description = "Returns a list of stocks not assigned to any product")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of unused stocks")
    @GetMapping("/unused")
    public List<StockDto> getUnused() {
        return stockService.getUnused();
    }
}
