package test;

import common.Packet;
import common.PacketType;
import common.dto.AuthDTO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import server.model.DatabaseManager;
import server.service.AuthService;

import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {

    @BeforeAll
    public static void init() {
        // Ensure database tables and default admin exist before tests
        DatabaseManager.initializeDatabase();
    }

    @Test
    public void testHandleLogin_Success_DefaultAdmin() {
        // Arrange: Using the default admin created in your DatabaseManager
        AuthDTO validDto = new AuthDTO("8888888888", "@Meysam888");
        Packet<AuthDTO> packet = new Packet<>(PacketType.ADMIN_AUTH, validDto, "TestApp");

        Packet<?> response = AuthService.handleLogin(packet);

        // Assert: Login should be successful
        assertEquals(PacketType.AUTH_SUCCESS, response.getType(), "Default admin login should succeed.");
        assertNotNull(response.getPayload(), "System must generate a token on successful login.");
    }

    @Test
    public void testHandleLogin_WrongPassword() {
        AuthDTO invalidDto = new AuthDTO("8888888888", "WrongPass123");
        Packet<AuthDTO> packet = new Packet<>(PacketType.ADMIN_AUTH, invalidDto, "TestApp");

        Packet<?> response = AuthService.handleLogin(packet);

        assertEquals(PacketType.ERROR, response.getType(), "Login must fail with incorrect password.");
    }

    @Test
    public void testHandleLogin_MissingPayload() {
        Packet<?> nullPayloadPacket = new Packet<>(PacketType.REGULAR_AUTHENTICATION, null, "sender");

        Packet<?> response = AuthService.handleLogin(nullPayloadPacket);

        assertEquals(PacketType.ERROR, response.getType(), "Service should safely handle null payloads.");
    }
}