package com.example.shelfmaster.service;

import com.example.shelfmaster.controller.dto.StockDto;
import com.example.shelfmaster.models.Stock;
import com.example.shelfmaster.repository.StockRepository;
import com.example.shelfmaster.service.mapper.StockMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Service for CRUD operations on stock records.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class StockService implements CrudService<StockDto, UUID> {

    private final StockRepository stockRepository;
    private final StockMapper stockMapper;

    /**
     * Creates a new stock record.
     *
     * @param stockDto input stock data
     * @return created stock DTO
     * @throws IllegalArgumentException if quantity is invalid
     */
    @Override
    @Transactional
    public StockDto create(StockDto stockDto) {
        log.info("Creating stock that is in warehouse sector '{}'", stockDto.getWarehouseSector());
        if(stockDto.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than 0"
            );
        }
        Stock stock = stockMapper.convertToEntity(stockDto);
        return stockMapper.convertToDto(stockRepository.save(stock));
    }

    /**
     * Finds stock by ID.
     *
     * @param id stock ID
     * @return found stock DTO
     * @throws EntityNotFoundException if stock not found
     */
    @Override
    public StockDto getById(UUID id) {
        log.info("Getting stock with id '{}'", id);
        Stock stock = stockRepository.findById(id).orElseThrow(() -> new
                EntityNotFoundException(
                "Stock with id " + id + " not found"
        ));
        return stockMapper.convertToDto(stock);
    }

    /**
     * Returns all stocks sorted by warehouse sector.
     *
     * @return list of stock DTOs
     */
    @Override
    public List<StockDto> getAll() {
        log.info("Getting all stocks");
        List<Stock> stocks = stockRepository.findAll(Sort.by(Sort.Direction.ASC, "warehouseSector"));
        return stockMapper.convertManyToDto(stocks);
    }

    /**
     * Updates stock by ID.
     *
     * @param id       stock ID
     * @param stockDto new stock data
     * @return updated stock DTO
     * @throws EntityNotFoundException if stock not found
     */
    @Override
    @Transactional
    public StockDto updateById(UUID id, StockDto stockDto) {
        log.info("Updating stock with ID '{}'", id);
        Stock stock = stockRepository.findById(id).orElseThrow(() -> new
                EntityNotFoundException(
                "Stock with id " + id + " not found"
        ));
        stockMapper.updateEntityFromDto(stockDto, stock);
        return stockMapper.convertToDto(stockRepository.save(stock));
    }

    /**
     * Deletes stock by ID.
     *
     * @param id stock ID
     * @throws EntityNotFoundException if stock not found
     */
    @Override
    @Transactional
    public void deleteById(UUID id) {
        log.info("Deleting stock with ID '{}'", id);
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Stock not found with id: " + id
                ));
        stockRepository.delete(stock);
    }

    /**
     * Returns all unused stock records.
     *
     * @return list of unused stock DTOs
     */
    public List<StockDto> getUnused() {
        log.info("Retrieving all unused stock records");
        List<Stock> unusedStocks = stockRepository.findAllUnusedStocks();
        return stockMapper.convertManyToDto(unusedStocks);
    }
}
