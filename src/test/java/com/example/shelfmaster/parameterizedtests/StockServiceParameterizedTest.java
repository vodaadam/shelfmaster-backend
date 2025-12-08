package com.example.shelfmaster.parameterizedtests;

import com.example.shelfmaster.controller.dto.StockDto;
import com.example.shelfmaster.repository.StockRepository;
import com.example.shelfmaster.service.StockService;
import com.example.shelfmaster.service.mapper.StockMapper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.modelmapper.ModelMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class StockServiceParameterizedTest {

    private StockService createService() {
        StockRepository stockRepository = mock(StockRepository.class);
        StockMapper mapper = new StockMapper(new ModelMapper(), null);
        return new StockService(stockRepository, mapper);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10})
    void create_shouldFailForNonPositiveQuantity(int invalidQty) {
        StockService stockService = createService();

        StockDto dto = new StockDto();
        dto.setWarehouseSector("X1");
        dto.setQuantity(invalidQty);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> stockService.create(dto)
        );

        assertTrue(ex.getMessage().contains("Quantity must be greater than 0"));
    }
}
