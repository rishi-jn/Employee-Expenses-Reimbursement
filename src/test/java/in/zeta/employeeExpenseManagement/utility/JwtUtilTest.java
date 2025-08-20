package in.zeta.employeeExpenseManagement.utility;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret",
                "mySuperSecretKeymySuperSecretKeymySuperSecretKeymySuperSecretKey12345678");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 2000L);
    }

    @Test
    void testGenerateAndExtractEmail() {
        String email = "test@example.com";
        String token = jwtUtil.generateToken(email);
        assertNotNull(token);
        String extracted = jwtUtil.extractEmail(token);
        assertEquals(email, extracted);
    }

    @Test
    void testValidateToken_Valid() {
        String token = jwtUtil.generateToken("valid@example.com");
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void testValidateToken_Expired() throws InterruptedException {
        ReflectionTestUtils.setField(jwtUtil, "expiration", 100L);
        String token = jwtUtil.generateToken("expired@example.com");
        TimeUnit.MILLISECONDS.sleep(200);
        assertFalse(jwtUtil.validateToken(token));
    }

    @Test
    void testValidateToken_InvalidToken() {
        String invalidToken = "invalid.token.value";
        assertFalse(jwtUtil.validateToken(invalidToken));
    }

    @Test
    void testValidateToken_WithWrongSignature() {
        String email = "wrong@example.com";
        String token = jwtUtil.generateToken(email);
        JwtUtil wrongJwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(wrongJwtUtil, "secret", "anotherSecretKeyanotherSecretKeyanotherSecretKey");
        ReflectionTestUtils.setField(wrongJwtUtil, "expiration", 2000L);
        assertFalse(wrongJwtUtil.validateToken(token));
    }
}
