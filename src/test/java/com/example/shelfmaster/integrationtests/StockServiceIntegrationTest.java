package com.example.shelfmaster.integrationtests;

import com.example.shelfmaster.controller.dto.StockDto;
import com.example.shelfmaster.service.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class StockServiceIntegrationTest {

    @Autowired
    private StockService stockService;

    @Test
    void createAndGetAll_shouldWorkWithRealDb() {
        StockDto dto = new StockDto();
        dto.setWarehouseSector("C3");
        dto.setQuantity(5);

        StockDto created = stockService.create(dto);
        assertNotNull(created.getId());

        List<StockDto> all = stockService.getAll();
        assertTrue(all.stream().anyMatch(s -> "C3".equals(s.getWarehouseSector())));
    }
}

