package test;

import common.Packet;
import common.PacketType;
import common.dto.AddRegularUserDTO;
import common.dto.FinancialDTO;
import org.junit.jupiter.api.*;
import server.model.DatabaseManager;
import server.service.BrokerService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BrokerServiceTest {

    static final String BROKER_ID = "broker_test_1";

    @BeforeAll
    static void setup() throws Exception {
        DatabaseManager.initializeDatabase();
        
        try (Connection conn = DatabaseManager.getConnection()) {
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT OR IGNORE INTO users (national_id, password, role, balance) VALUES (?, ?, ?, ?)")) {
                
                pstmt.setString(1, BROKER_ID);
                pstmt.setString(2, "pass");
                pstmt.setString(3, "BROKER");
                pstmt.setBigDecimal(4, BigDecimal.ZERO);
                pstmt.executeUpdate();

                pstmt.setString(1, "reg_test_1");
                pstmt.setString(2, "pass");
                pstmt.setString(3, "REGULAR");
                pstmt.setBigDecimal(4, BigDecimal.valueOf(100.0));
                pstmt.executeUpdate();
            }
        }
    }

    @Test
    @Order(1)
    void testAddRegularUser_Success() {
        AddRegularUserDTO dto = new AddRegularUserDTO("9999999999", "Ali", "Rezaei", "pass123", "12345", BigDecimal.valueOf(500.0));
        Packet<AddRegularUserDTO> packet = new Packet<>(PacketType.ADD_REGULAR_USER, dto, BROKER_ID);
        
        Packet<?> response = BrokerService.handle(packet);
        assertEquals(PacketType.ADD_REGULAR_USER, response.getType(), "Broker should be able to add a regular user.");
    }

    @Test
    @Order(2)
    void testDepositToUser_Success() {
        FinancialDTO dto = new FinancialDTO("reg_test_1", BigDecimal.valueOf(1000.0));
        Packet<FinancialDTO> packet = new Packet<>(PacketType.DEPOSIT_TO_USER, dto, BROKER_ID);
        
        Packet<?> response = BrokerService.handle(packet);
        assertNotEquals(PacketType.ERROR, response.getType(), "Deposit should be successful.");
    }

    @Test
    @Order(3)
    void testDepositToUser_NegativeAmount() {
        FinancialDTO dto = new FinancialDTO("reg_test_1", BigDecimal.valueOf(-50.0));
        Packet<FinancialDTO> packet = new Packet<>(PacketType.DEPOSIT_TO_USER, dto, BROKER_ID);
        
        Packet<?> response = BrokerService.handle(packet);
        assertEquals(PacketType.ERROR, response.getType(), "System must block negative deposits.");
    }
}