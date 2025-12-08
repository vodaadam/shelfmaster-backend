package com.example.shelfmaster.unittests;

import com.example.shelfmaster.controller.dto.StockDto;
import com.example.shelfmaster.models.Stock;
import com.example.shelfmaster.repository.StockRepository;
import com.example.shelfmaster.service.StockService;
import com.example.shelfmaster.service.mapper.StockMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import org.springframework.data.domain.Sort;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StockServiceUnitTest {

    private StockRepository stockRepository;
    private StockService stockService;

    @BeforeEach
    void setUp() {
        stockRepository = mock(StockRepository.class);
        StockMapper stockMapper = new StockMapper(new ModelMapper(), null);
        stockService = new StockService(stockRepository, stockMapper);
    }

    @Test
    void create_shouldThrow_whenQuantityNotPositive() {
        StockDto dto = new StockDto(null, "A1", 0);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> stockService.create(dto)
        );

        assertTrue(ex.getMessage().contains("Quantity must be greater than 0"));
    }

    @Test
    void getAll_shouldReturnMappedDtos() {
        Stock s = new Stock(UUID.randomUUID(), "B2", 10);

        when(stockRepository.findAll(any(Sort.class)))
                .thenReturn(List.of(s));

        List<StockDto> result = stockService.getAll();

        assertEquals(1, result.size());
        assertEquals("B2", result.getFirst().getWarehouseSector());
    }


    @Test
    void deleteById_shouldThrow_whenNotFound() {
        UUID id = UUID.randomUUID();
        when(stockRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> stockService.deleteById(id));
    }
}
