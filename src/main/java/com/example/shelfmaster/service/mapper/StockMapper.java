package com.example.shelfmaster.service.mapper;

import com.example.shelfmaster.controller.dto.StockDto;
import com.example.shelfmaster.models.Stock;
import com.example.shelfmaster.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StockMapper implements EntityMapper<Stock, StockDto> {
    private final ModelMapper modelMapper;
    private final ProductRepository productRepository;

    public StockMapper(ModelMapper modelMapper, ProductRepository productRepository) {
        this.modelMapper = modelMapper;
        this.productRepository = productRepository;
    }

    @PostConstruct
    public void setupMapper() {
        modelMapper.emptyTypeMap(StockDto.class, Stock.class)
                .addMappings(mapper -> {
                    mapper.map(StockDto::getId, Stock::setId);
                    mapper.map(StockDto::getWarehouseSector, Stock::setWarehouseSector);
                    mapper.map(StockDto::getQuantity, Stock::setQuantity);
                });

        modelMapper.emptyTypeMap(Stock.class, StockDto.class)
                .addMappings(mapper -> {
                    mapper.map(Stock::getId, StockDto::setId);
                    mapper.map(Stock::getWarehouseSector, StockDto::setWarehouseSector);
                    mapper.map(Stock::getQuantity, StockDto::setQuantity);
                });
    }

    @Override
    public Stock convertToEntity(StockDto stockDto) {
        return modelMapper.map(stockDto, Stock.class);
    }


    @Override
    public StockDto convertToDto(Stock stock) {
        return modelMapper.map(stock, StockDto.class);
    }

    @Override
    public List<StockDto> convertManyToDto(List<Stock> stocks) {
        return stocks.stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public void updateEntityFromDto(StockDto stockDto, Stock stock) {
        modelMapper.map(stockDto, stock);
    }
}
