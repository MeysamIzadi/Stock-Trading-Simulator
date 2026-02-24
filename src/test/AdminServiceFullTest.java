package test;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import common.Packet;
import common.PacketType;
import common.dto.AddBrokerDTO;
import common.dto.AddStockDTO;
import common.dto.RemoveStockDTO;

import server.model.DatabaseManager;
import server.model.MarketStatus;
import server.service.AdminService;

import java.math.BigDecimal;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AdminServiceFullTest {

    static final String ADMIN_ID = "8888888888";

    @BeforeAll
    static void setup() {
        DatabaseManager.initializeDatabase();
    }

    // =====================================
    // MARKET TESTS
    // =====================================

    @Test
    @Order(1)
    void testOpenMarket() {
        Packet<?> p = new Packet<>(PacketType.OPEN_MARKET, null, ADMIN_ID);
        Packet<?> r = AdminService.handle(p);

        assertEquals(PacketType.OPEN_MARKET, r.getType());
        assertTrue(MarketStatus.isOpen());
    }

    @Test
    @Order(2)
    void testCloseMarket() {
        Packet<?> p = new Packet<>(PacketType.CLOSE_MARKET, null, ADMIN_ID);
        Packet<?> r = AdminService.handle(p);

        assertEquals(PacketType.CLOSE_MARKET, r.getType());
        assertFalse(MarketStatus.isOpen());
    }

    // =====================================
    // ADD BROKER
    // =====================================

    @Test
    @Order(3)
    void testAddBrokerSuccess() {

        AddBrokerDTO dto =
                new AddBrokerDTO(
                        "1111111111",
                        "Ali",
                        "Test",
                        "Aa@12345",
                        "9999999999");

        Packet<?> p =
                new Packet<>(PacketType.ADD_BROKER_USER, dto, ADMIN_ID);

        Packet<?> r = AdminService.handle(p);

        assertNotNull(r);
        assertNotEquals(PacketType.ERROR, r.getType());
    }

    @Test
    @Order(4)
    void testAddBrokerDuplicate() {

        AddBrokerDTO dto =
                new AddBrokerDTO(
                        "1111111111",   // duplicate
                        "Ali",
                        "Test",
                        "Aa@12345",
                        "9999999999");

        Packet<?> p =
                new Packet<>(PacketType.ADD_BROKER_USER, dto, ADMIN_ID);

        Packet<?> r = AdminService.handle(p);

        assertEquals(PacketType.ERROR, r.getType());
    }

    @Test
    @Order(5)
    void testAddBrokerWrongPayload() {
        Packet<?> p =
                new Packet<>(PacketType.ADD_BROKER_USER, "WRONG", ADMIN_ID);

        Packet<?> r = AdminService.handle(p);

        assertEquals(PacketType.ERROR, r.getType());
    }

    // =====================================
    // REMOVE BROKER
    // =====================================

    @Test
    @Order(6)
    void testRemoveBrokerSuccess() {

        Packet<?> p =
                new Packet<>(PacketType.REMOVE_BROKER_USER,
                        "1111111111",
                        ADMIN_ID);

        Packet<?> r = AdminService.handle(p);

        assertNotNull(r);
    }

    @Test
    @Order(7)
    void testRemoveBrokerNotFound() {

        Packet<?> p =
                new Packet<>(PacketType.REMOVE_BROKER_USER,
                        "0000000000",
                        ADMIN_ID);

        Packet<?> r = AdminService.handle(p);

        assertEquals(PacketType.ERROR, r.getType());
    }

    // =====================================
    // ADD STOCK
    // =====================================

    @Test
    @Order(8)
    void testAddStockSuccess() {

        AddStockDTO dto =
                new AddStockDTO(
                        "Apple",
                        "AAPL",
                        new BigDecimal("100"),
                        "10",
                        5);

        Packet<?> p =
                new Packet<>(PacketType.ADD_STOCK, dto, ADMIN_ID);

        Packet<?> r = AdminService.handle(p);

        assertNotNull(r);
    }

    @Test
    @Order(9)
    void testAddStockDuplicate() {
        AddStockDTO dto =
                new AddStockDTO(
                        "Apple",
                        "AAPL",   // duplicate
                        new BigDecimal("100"),
                        "10",
                        5);

        Packet<?> p =
                new Packet<>(PacketType.ADD_STOCK, dto, ADMIN_ID);

        Packet<?> r = AdminService.handle(p);

        assertEquals(PacketType.ERROR, r.getType());
    }

    @Test
    @Order(10)
    void testAddStockWrongPayload() {

        Packet<?> p =
                new Packet<>(PacketType.ADD_STOCK, "WRONG", ADMIN_ID);

        Packet<?> r = AdminService.handle(p);

        assertEquals(PacketType.ERROR, r.getType());
    }

    // =====================================
    // REMOVE STOCK
    // =====================================

    @Test
    @Order(11)
    void testRemoveStockSuccess() {

        RemoveStockDTO dto = new RemoveStockDTO("AAPL");

        Packet<?> p =
                new Packet<>(PacketType.REMOVE_STOCK, dto, ADMIN_ID);

        Packet<?> r = AdminService.handle(p);

        assertNotNull(r);
    }

    @Test
    @Order(12)
    void testRemoveStockNotFound() {

        RemoveStockDTO dto = new RemoveStockDTO("XXXX");

        Packet<?> p =
                new Packet<>(PacketType.REMOVE_STOCK, dto, ADMIN_ID);

        Packet<?> r = AdminService.handle(p);

        assertEquals(PacketType.ERROR, r.getType());
    }

    // =====================================
    // VIEW USERS
    // =====================================

    @Test
    @Order(13)
    void testViewUsers() {

        Packet<?> p =
                new Packet<>(PacketType.VIEW_USERS, null, ADMIN_ID);

        Packet<?> r = AdminService.handle(p);

        assertNotNull(r.getPayload());
    }

    @Test
    @Order(14)
    void testAddStock_NegativePrice() {
        AddStockDTO dto = new AddStockDTO(
                "Bad Stock",
                "BAD",
                new BigDecimal("-50.0"),
                "100",
                5);

        Packet<?> p = new Packet<>(PacketType.ADD_STOCK, dto, ADMIN_ID);
        Packet<?> r = AdminService.handle(p);

        assertEquals(PacketType.ERROR, r.getType(), "Admin should not be able to add a stock with negative price.");
    }
}