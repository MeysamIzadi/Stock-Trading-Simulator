package test;

import common.Packet;
import common.PacketType;
import common.dto.AuthDTO;
import org.junit.jupiter.api.Test;
import server.service.AuthService;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AuthServiceTest {

    @Test
    public void testHandleLogin_MissingPayload() {
        Packet<?> nullPayloadPacket = new Packet<>(PacketType.REGULAR_AUTHENTICATION, null, "sender");
        Packet<?> response = AuthService.handleLogin(nullPayloadPacket);
        
        assertEquals(PacketType.ERROR, response.getType(), "Null payload should be handled safely");
        assertEquals("Invalid data format.", response.getPayload());
    }

    @Test
    public void testHandleLogin_BrokerInvalidStringFormat() {
        Packet<String> badBrokerPacket = new Packet<>(PacketType.BROKER_AUTH, "1234567890mypassword", "sender");
        Packet<?> response = AuthService.handleLogin(badBrokerPacket);
        
        assertEquals(PacketType.ERROR, response.getType(), "Should fail if string is not split correctly by ':'");
        assertEquals("Invalid data format.", response.getPayload());
    }

    @Test
    public void testHandleLogin_UnknownPacketType() {
        AuthDTO validDto = new AuthDTO("123", "pass");
        Packet<AuthDTO> weirdPacket = new Packet<>(PacketType.PORTFOLIO, validDto, "sender");
        Packet<?> response = AuthService.handleLogin(weirdPacket);
        
        assertEquals(PacketType.ERROR, response.getType());
        assertEquals("Unknown authentication type.", response.getPayload());
    }
}