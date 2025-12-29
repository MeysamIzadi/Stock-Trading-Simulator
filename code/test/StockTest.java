package test;

import domain.asset.Stock;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class StockTest {

    @Test
    void testCreateStockSuccessfully() {
        Stock stock = new Stock(
                "AAPL",
                "Apple Inc",
                new BigDecimal("150.0"),
                100
        );
    }

    @Test
    void testInitialPriceSavedInHistory() {
        Stock stock = new Stock(
                "AAPL",
                "Apple Inc",
                new BigDecimal("150.0"),
                100
        );
        assertEquals(1, stock.getPriceHistory().size());

        assertEquals(
                new BigDecimal("150.0"),
                stock.getPriceHistory().get(0).getPrice()
        );
    }


    @Test
    void testUpdatePrice() {
        Stock stock = new Stock("AAPL",
                "Apple Inc",
                new BigDecimal("150.0"),
                100
        );

        stock.updatePrice( new BigDecimal("160.0"));

        assertEquals(new BigDecimal("160.0"), stock.getCurrentPrice());

        assertEquals(2, stock.getPriceHistory().size());
    }

    @Test
    void testAdjustQuantity() {
        Stock stock = new Stock("AAPL",
                "Apple Inc",
                new BigDecimal("150.0"),
                100
        );

        stock.adjustQuantity(-20);

        assertEquals(80, stock.getAvailableQuantity());
    }

    @Test
    void testAveragePrice() {
        Stock stock = new Stock("AAPL", "Apple Inc", new BigDecimal("100.0"), 100);
        stock.updatePrice(new BigDecimal("200.0"));


        BigDecimal expected = new BigDecimal("150.0");
        assertTrue(stock.getAveragePrice().compareTo(expected) == 0);
    }

    @Test
    void testInvalidInitialPrice() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Stock("AAPL",
                    "Apple Inc",
                    new BigDecimal("-10.0"),
                    100
            );
        });
    }

    @Test
    void testInvalidQuantityAdjustment() {
        Stock stock = new Stock("AAPL",
                "Apple Inc",
                new BigDecimal("100.0"),
                10
        );

        assertThrows(IllegalStateException.class, () -> {
            stock.adjustQuantity(-20);
        });
    }
}