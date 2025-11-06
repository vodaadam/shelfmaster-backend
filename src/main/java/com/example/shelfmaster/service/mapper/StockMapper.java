package com.example.shelfmaster.service.mapper;

import com.example.shelfmaster.controller.dto.StockDto;
import com.example.shelfmaster.models.Product;
import com.example.shelfmaster.models.Stock;
import com.example.shelfmaster.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
                    mapper.skip(Stock::setProduct);
                });

        modelMapper.emptyTypeMap(Stock.class, StockDto.class)
                .addMappings(mapper -> {
                    mapper.map(Stock::getId, StockDto::setId);
                    mapper.map(Stock::getWarehouseSector, StockDto::setWarehouseSector);
                    mapper.map(Stock::getQuantity, StockDto::setQuantity);
                    mapper.skip(StockDto::setProductId);
                });
    }

    @Override
    public Stock convertToEntity(StockDto stockDto) {
        Stock stock = modelMapper.map(stockDto, Stock.class);
        stock.setProduct(
                productRepository.findById(stockDto.getId()).orElse(null)
        );
        return stock;
    }


    @Override
    public StockDto convertToDto(Stock stock) {
        StockDto stockDto = modelMapper.map(stock, StockDto.class);
        stockDto.setProductId(
                stock.getProduct() == null
                        ? null
                        : stock.getProduct().getId()
        );
        return stockDto;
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
        stock.setProduct(
                productRepository.findById(stockDto.getId()).orElse(null)
        );
    }
}
