package test;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import server.util.TokenManager;

public class TokenManagerTest {

    @Test
    void generateAndValidate() {
        String token = TokenManager.generateToken("123");
        assertTrue(TokenManager.validateToken(token, "123"));

        TokenManager.removeToken(token);
        assertFalse(TokenManager.validateToken(token, "123"));
    }
}