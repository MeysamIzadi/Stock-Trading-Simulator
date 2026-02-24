package test;

import common.Packet;
import common.PacketType;
import common.dto.BuySellDTO;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import server.model.DatabaseManager;
import server.model.MarketStatus;
import server.service.RegularUserService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;

import static org.junit.jupiter.api.Assertions.*;

public class RegularUserServiceTest {

    @BeforeAll
    public static void setupRealDatabaseWithTestData() throws Exception {
        DatabaseManager.initializeDatabase();

        // Inject temporary test data into the real database
        try (Connection conn = DatabaseManager.getConnection()) {
            // Create a temporary user
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT OR IGNORE INTO users (national_id, password, role, balance) VALUES (?, ?, ?, ?)")) {
                pstmt.setString(1, "test_user_999");
                pstmt.setString(2, "pass");
                pstmt.setString(3, "REGULAR");
                pstmt.setBigDecimal(4, BigDecimal.valueOf(5000.0));
                pstmt.executeUpdate();
            }

            // Create a temporary stock (توجه: نام ستون به symbol تغییر یافت)
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT OR IGNORE INTO stocks (symbol, name, price, quantity) VALUES (?, ?, ?, ?)")) {
                pstmt.setString(1, "TEST_STK");
                pstmt.setString(2, "Test Stock Inc.");
                pstmt.setBigDecimal(3, BigDecimal.valueOf(150.0));
                pstmt.setInt(4, 100);
                pstmt.executeUpdate();
            }
        }
    }

    @AfterAll
    public static void cleanUpTestData() throws Exception {
        // Clean up the temporary data so we don't pollute the real database
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.createStatement().executeUpdate("DELETE FROM users WHERE national_id = 'test_user_999'");
            // توجه: در خط زیر هم نام ستون به symbol تغییر یافت
            conn.createStatement().executeUpdate("DELETE FROM stocks WHERE symbol = 'TEST_STK'");
            conn.createStatement().executeUpdate("DELETE FROM transactions WHERE national_id = 'test_user_999'");
        }
    }

    @BeforeEach
    void setUp() {
        MarketStatus.setOpen(true);
    }

    // ================== BUY STOCK TESTS ==================

    @Test
    public void testBuyStock_Success_HappyPath() {
        // Arrange: valid user buys 10 shares of TEST_STK at 150.0 ($1500 total)
        BuySellDTO buyDto = new BuySellDTO("TEST_STK", 10, BigDecimal.valueOf(150.0));
        Packet<BuySellDTO> packet = new Packet<>(PacketType.BUY_STOCK, buyDto, "test_user_999");

        // Act
        Packet<?> response = RegularUserService.handle(packet);

        // Assert: It should not be an ERROR packet if logic is correct
        assertNotEquals(PacketType.ERROR, response.getType(), "Buy stock should succeed for valid user with enough balance.");
    }

    @Test
    public void testBuyStock_MarketClosed() {
        MarketStatus.setOpen(false);
        Packet<BuySellDTO> packet = new Packet<>(PacketType.BUY_STOCK,
                new BuySellDTO("TEST_STK", 10, BigDecimal.valueOf(150.0)), "test_user_999");

        Packet<?> response = RegularUserService.handle(packet);

        assertEquals(PacketType.ERROR, response.getType(),
                "Service must reject buy requests when market is closed.");
    }

    @Test
    public void testBuyStock_NegativeQuantity() {
        Packet<BuySellDTO> packet = new Packet<>(PacketType.BUY_STOCK,
                new BuySellDTO("TEST_STK", -50, BigDecimal.valueOf(150.0)), "test_user_999");

        Packet<?> response = RegularUserService.handle(packet);

        assertEquals(PacketType.ERROR, response.getType(), "Service must block negative quantity inputs.");
    }

    // ================== GENERAL REQS ==================

    @Test
    public void testViewMarketStatus() {
        MarketStatus.setOpen(true);
        Packet<String> request = new Packet<>(PacketType.VIEW_MARKET_STATUS, null, "test_user_999");

        Packet<?> response = RegularUserService.handle(request);

        assertEquals(PacketType.VIEW_MARKET_STATUS, response.getType());
        assertEquals("OPEN", response.getPayload(), "Payload should return 'OPEN' string.");
    }

    // ================== SELL STOCK TESTS ==================
    @Test
    public void testSellStock_NotEnoughQuantity() {
        // کاربر می‌خواهد ۵۰ سهم بفروشد در حالی که در پورتفوی خود ندارد
        Packet<BuySellDTO> packet = new Packet<>(PacketType.SELL_STOCK,
                new BuySellDTO("TEST_STK", 50, BigDecimal.valueOf(150.0)), "test_user_999");

        Packet<?> response = RegularUserService.handle(packet);
        assertEquals(PacketType.ERROR, response.getType(), "Should prevent selling more stocks than owned.");
    }

    // ================== WITHDRAW TESTS ==================
    @Test
    public void testWithdrawFunds_InsufficientBalance() {
        common.dto.FinancialDTO dto = new common.dto.FinancialDTO("test_user_999", BigDecimal.valueOf(10000.0));
        Packet<common.dto.FinancialDTO> packet = new Packet<>(PacketType.WITHDRAW_FUNDS, dto, "test_user_999");

        Packet<?> response = RegularUserService.handle(packet);
        assertEquals(PacketType.ERROR, response.getType(), "Must block withdrawal if balance is insufficient.");
    }

    @Test
    public void testWithdrawFunds_NegativeAmount() {
        common.dto.FinancialDTO dto = new common.dto.FinancialDTO("test_user_999", BigDecimal.valueOf(-100.0));
        Packet<common.dto.FinancialDTO> packet = new Packet<>(PacketType.WITHDRAW_FUNDS, dto, "test_user_999");

        Packet<?> response = RegularUserService.handle(packet);
        assertEquals(PacketType.ERROR, response.getType(), "Must block negative withdrawal amount.");
    }

    @Test
    public void testSellStock_MarketClosed() {
        MarketStatus.setOpen(false);
        Packet<BuySellDTO> packet = new Packet<>(PacketType.SELL_STOCK,
                new BuySellDTO("TEST_STK", 10, BigDecimal.valueOf(150.0)), "test_user_999");

        Packet<?> response = RegularUserService.handle(packet);
        assertEquals(PacketType.ERROR, response.getType(), "Service must reject sell requests when market is closed.");
    }

    @Test
    public void testSellStock_NegativeQuantity() {
        Packet<BuySellDTO> packet = new Packet<>(PacketType.SELL_STOCK,
                new BuySellDTO("TEST_STK", -10, BigDecimal.valueOf(150.0)), "test_user_999");

        Packet<?> response = RegularUserService.handle(packet);
        assertEquals(PacketType.ERROR, response.getType(), "Service must block negative quantity in sell requests.");
    }

    @Test
    public void testWithdrawFunds_ZeroAmount() {
        common.dto.FinancialDTO dto = new common.dto.FinancialDTO("test_user_999", BigDecimal.ZERO);
        Packet<common.dto.FinancialDTO> packet = new Packet<>(PacketType.WITHDRAW_FUNDS, dto, "test_user_999");

        Packet<?> response = RegularUserService.handle(packet);
        assertEquals(PacketType.ERROR, response.getType(), "Must block withdrawal of EXACTLY zero amount.");
    }
}