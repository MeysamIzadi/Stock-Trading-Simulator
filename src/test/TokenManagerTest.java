package test;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import server.util.TokenManager;

public class TokenManagerTest {

    @Test
    void testGenerateAndValidate_Success() {
        String userId = "1234567890";
        String token = TokenManager.generateToken(userId);

        assertNotNull(token, "Generated token should not be null.");
        assertTrue(TokenManager.validateToken(token, userId), "Token should be valid for the correct user.");
    }

    @Test
    void testValidate_WrongUser_ShouldFail() {
        String token = TokenManager.generateToken("userA");
        assertFalse(TokenManager.validateToken(token, "userB"),
                "Validation must fail for a mismatched user ID.");
    }

    @Test
    void testValidate_NullValues_ShouldFail() {
        assertFalse(TokenManager.validateToken(null, "123"));
        assertFalse(TokenManager.validateToken("some-token", null));
        assertFalse(TokenManager.validateToken(null, null));
    }

    @Test
    void testRemoveToken() {
        String token = TokenManager.generateToken("admin");
        TokenManager.removeToken(token);
        assertFalse(TokenManager.validateToken(token, "admin"),
                "Token should be invalid after removal.");

        assertDoesNotThrow(() -> TokenManager.removeToken("non-existent-token"));
        assertDoesNotThrow(() -> TokenManager.removeToken(null));
    }
}