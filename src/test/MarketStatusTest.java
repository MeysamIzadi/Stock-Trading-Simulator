package test;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import server.model.MarketStatus;

public class MarketStatusTest {

    @BeforeEach
    void setUp() {
        MarketStatus.setOpen(false);
    }

    @Test
    void testInitialState_ShouldBeClosed() {
        assertFalse(MarketStatus.isOpen(), "Market should be closed by default.");
    }

    @Test
    void testOpenCloseMarket_Success() {
        MarketStatus.setOpen(true);
        assertTrue(MarketStatus.isOpen(), "Market should be OPEN after setting it to true.");

        MarketStatus.setOpen(false);
        assertFalse(MarketStatus.isOpen(), "Market should be CLOSED after setting it to false.");
    }

    @Test
    void testMultipleStateChanges() {
        MarketStatus.setOpen(true);
        MarketStatus.setOpen(true);
        assertTrue(MarketStatus.isOpen());

        MarketStatus.setOpen(false);
        assertFalse(MarketStatus.isOpen());
    }
}