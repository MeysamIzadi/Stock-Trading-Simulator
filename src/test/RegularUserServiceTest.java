package test;

import common.Packet;
import common.PacketType;
import common.dto.BuySellDTO;
import common.dto.CancelOrderDTO;
import server.model.MarketStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import server.service.RegularUserService;

import static org.junit.jupiter.api.Assertions.*;

public class RegularUserServiceTest {

    @BeforeEach
    void setUp() {
        MarketStatus.setOpen(true);
    }

    // ================== BUY STOCK TESTS ==================

    @Test
    public void testBuyStock_MarketClosed() {
        MarketStatus.setOpen(false); 
        Packet<BuySellDTO> packet = new Packet<>(PacketType.BUY_STOCK, new BuySellDTO("AAPL", 10, 150.0), "user1");
        Packet<?> response = RegularUserService.handle(packet);
        
        assertEquals(PacketType.ERROR, response.getType(), "Should fail if market is closed");
        assertEquals("Market is CLOSED.", response.getPayload());
    }

    @Test
    public void testBuyStock_InvalidPayloadType() {
        Packet<String> maliciousPacket = new Packet<>(PacketType.BUY_STOCK, "I am hacking you", "user1");
        Packet<?> response = RegularUserService.handle(maliciousPacket);
        
        assertEquals(PacketType.ERROR, response.getType(), "Should detect invalid payload type");
        assertEquals("Invalid data.", response.getPayload());
    }

    @Test
    public void testBuyStock_NegativeQuantity() {
        Packet<BuySellDTO> packet = new Packet<>(PacketType.BUY_STOCK, new BuySellDTO("AAPL", -50, 150.0), "user1");
        Packet<?> response = RegularUserService.handle(packet);
        
        assertEquals(PacketType.ERROR, response.getType(), "Should block negative quantity");
        assertEquals("Invalid quantity or price.", response.getPayload());
    }

    @Test
    public void testBuyStock_ZeroPrice() {
        Packet<BuySellDTO> packet = new Packet<>(PacketType.BUY_STOCK, new BuySellDTO("AAPL", 10, 0.0), "user1");
        Packet<?> response = RegularUserService.handle(packet);
        
        assertEquals(PacketType.ERROR, response.getType(), "Should block zero price");
    }

    // ================== SELL STOCK TESTS ==================

    @Test
    public void testSellStock_InvalidPayload() {
        Packet<Double> badPacket = new Packet<>(PacketType.SELL_STOCK, 99.99, "user1");
        Packet<?> response = RegularUserService.handle(badPacket);
        
        assertEquals(PacketType.ERROR, response.getType());
        assertEquals("Invalid data.", response.getPayload());
    }

    // ================== CANCEL ORDER TESTS ==================

    @Test
    public void testCancelOrder_InvalidPayloadType() {
        Packet<Integer> badPacket = new Packet<>(PacketType.CANCEL_ORDER, 123, "user1");
        Packet<?> response = RegularUserService.handle(badPacket);
        
        assertEquals(PacketType.ERROR, response.getType());
        assertEquals("Invalid data.", response.getPayload());
    }
}