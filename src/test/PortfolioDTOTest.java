package test;

import common.dto.PortfolioDTO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PortfolioDTOTest {

    @Test
    public void testGetTotalValue_NormalValues() {
        PortfolioDTO p = new PortfolioDTO("GOOGL", "Google", 10, 150.5);
        assertEquals(1505.0, p.getTotalValue(), 0.0001);
    }

    @Test
    public void testGetTotalValue_ZeroQuantity() {
        PortfolioDTO p = new PortfolioDTO("TSLA", "Tesla", 0, 250.0);
        assertEquals(0.0, p.getTotalValue(), 0.0001);
    }

    @Test
    public void testGetTotalValue_ZeroPrice() {
        PortfolioDTO p = new PortfolioDTO("BAD", "Bad Stock", 100, 0.0);
        assertEquals(0.0, p.getTotalValue(), 0.0001);
    }

    @Test
    public void testGetTotalValue_LargeNumbers() {
        PortfolioDTO p = new PortfolioDTO("BRK.A", "Berkshire", 1000, 500000.0);
        assertEquals(500000000.0, p.getTotalValue(), 0.0001);
    }

    @Test
    public void testGetTotalValue_NegativeQuantity() {
        PortfolioDTO p = new PortfolioDTO("BUG", "Buggy Stock", -5, 100.0);
        assertEquals(-500.0, p.getTotalValue(), 0.0001);
    }

    @Test
    public void testDtoGetters_ShouldReturnExactValues() {
        PortfolioDTO p = new PortfolioDTO("AAPL", "Apple Inc.", 50, 150.25);

        assertEquals("AAPL", p.getStockSymbol(), "Symbol mismatch");
        assertEquals("Apple Inc.", p.getStockName(), "Name mismatch");
        assertEquals(50, p.getQuantity(), "Quantity mismatch");
        assertEquals(150.25, p.getCurrentPrice(), 0.0001, "Price mismatch");
    }
}