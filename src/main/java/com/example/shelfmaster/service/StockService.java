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

@Service
@Slf4j
@RequiredArgsConstructor
public class StockService implements CrudService<StockDto, UUID> {

    private final StockRepository stockRepository;
    private final StockMapper stockMapper;

    @Override
    @Transactional
    public StockDto create(StockDto stockDto) {
        if (stockDto == null) {
            throw new IllegalArgumentException(
                    "StockDto cannot be null."
            );
        }
        log.info("Creating stock that is in warehouse sector '{}'", stockDto.getWarehouseSector());
        Stock stock = stockMapper.convertToEntity(stockDto);
        return stockMapper.convertToDto(stockRepository.save(stock));
    }

    @Override
    public StockDto getById(UUID id) {
        Stock stock = stockRepository.findById(id).orElseThrow(() -> new
                EntityNotFoundException(
                "Stock with id " + id + " not found"
        ));
        return stockMapper.convertToDto(stock);
    }

    @Override
    @Transactional
    public List<StockDto> getAll() {
        List<Stock> stocks = stockRepository.findAll(Sort.by(Sort.Direction.ASC, "warehouseSector"));
        return stockMapper.convertManyToDto(stocks);
    }

    @Override
    @Transactional
    public StockDto updateById(UUID id, StockDto stockDto) {
        log.info("Updating stock with ID '{}'", id);
        if (stockDto == null) {
            throw new IllegalArgumentException(
                    "Stock cannot be null."
            );
        }
        Stock stock = stockRepository.findById(id).orElseThrow(() -> new
                EntityNotFoundException(
                "Stock with id " + id + " not found"
        ));
        stockMapper.updateEntityFromDto(stockDto, stock);
        return stockMapper.convertToDto(stockRepository.save(stock));
    }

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
}
