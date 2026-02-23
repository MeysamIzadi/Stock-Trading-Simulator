package test;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import server.model.MarketStatus;

public class MarketStatusTest {

    @Test
    void openCloseMarket() {
        MarketStatus.setOpen(true);
        assertTrue(MarketStatus.isOpen());

        MarketStatus.setOpen(false);
        assertFalse(MarketStatus.isOpen());
    }
}