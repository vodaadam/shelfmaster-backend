package com.example.shelfmaster.acceptancetests;

import com.example.shelfmaster.controller.dto.StockDto;
import com.example.shelfmaster.models.Stock;
import com.example.shelfmaster.repository.StockRepository;
import com.example.shelfmaster.service.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance test for StockService – business scenario over real Spring context.
 */
@SpringBootTest
@Transactional
class StockServiceAcceptanceTest {

    @Autowired
    private StockService stockService;

    @Autowired
    private StockRepository stockRepository;

    @Test
    void createStock_withValidData_persistsAndReturnsCreatedStock() {
        // given
        StockDto input = new StockDto();
        input.setWarehouseSector("C4-01");
        input.setQuantity(10);

        StockDto created = stockService.create(input);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getWarehouseSector()).isEqualTo("C4-01");
        assertThat(created.getQuantity()).isEqualTo(10);

        Stock stockInDb = stockRepository.findById(created.getId()).orElseThrow();
        assertThat(stockInDb.getWarehouseSector()).isEqualTo("C4-01");
        assertThat(stockInDb.getQuantity()).isEqualTo(10);
    }

    @Test
    void getUnused_returnsOnlyStocksWithoutProduct() {
        Stock unused = new Stock();
        unused.setWarehouseSector("U-1");
        unused.setQuantity(5);
        stockRepository.save(unused);

        List<StockDto> unusedStocks = stockService.getUnused();

        assertThat(unusedStocks)
                .extracting(StockDto::getId)
                .contains(unused.getId());
    }
}

