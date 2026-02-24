package test;

import common.dto.PortfolioDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class PortfolioDTOTest {

    // Helper method for safe BigDecimal comparison in JUnit
    private void assertBigDecimalEquals(String expected, BigDecimal actual, String message) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), message);
    }

    private void assertBigDecimalEquals(String expected, BigDecimal actual) {
        assertBigDecimalEquals(expected, actual, null);
    }

    @Test
    public void testGetTotalValue_NormalValues() {
        PortfolioDTO p = new PortfolioDTO("GOOGL", "Google", 10, new BigDecimal("150.5"));
        assertBigDecimalEquals("1505.0", p.getTotalValue());
    }

    @Test
    public void testGetTotalValue_ZeroQuantity() {
        PortfolioDTO p = new PortfolioDTO("TSLA", "Tesla", 0, new BigDecimal("250.0"));
        assertBigDecimalEquals("0.0", p.getTotalValue());
    }

    @Test
    public void testGetTotalValue_ZeroPrice() {
        PortfolioDTO p = new PortfolioDTO("BAD", "Bad Stock", 100, BigDecimal.ZERO);
        assertBigDecimalEquals("0.0", p.getTotalValue());
    }

    @Test
    public void testGetTotalValue_LargeNumbers() {
        PortfolioDTO p = new PortfolioDTO("BRK.A", "Berkshire", 1000, new BigDecimal("500000.0"));
        assertBigDecimalEquals("500000000.0", p.getTotalValue());
    }

    @Test
    public void testGetTotalValue_NegativeQuantity() {
        // Edge case: testing negative inputs
        PortfolioDTO p = new PortfolioDTO("BUG", "Buggy Stock", -5, new BigDecimal("100.0"));
        assertBigDecimalEquals("-500.0", p.getTotalValue());
    }

    @Test
    public void testDtoGetters_ShouldReturnExactValues() {
        PortfolioDTO p = new PortfolioDTO("AAPL", "Apple Inc.", 50, new BigDecimal("150.25"));

        assertEquals("AAPL", p.getStockSymbol(), "Symbol mismatch");
        assertEquals("Apple Inc.", p.getStockName(), "Name mismatch");
        assertEquals(50, p.getQuantity(), "Quantity mismatch");

        // Use helper for price comparison
        assertBigDecimalEquals("150.25", p.getCurrentPrice(), "Price mismatch");
    }
}