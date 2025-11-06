package com.hdfclife.secureauthservice.service;

import com.hdfclife.secureauthservice.exception.InvalidJwtTokenException;
import com.hdfclife.secureauthservice.exception.JwtTokenExpiredException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final String jwtSecret = "0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0uniuneiconweornmcoirsmcoirscnrncornsoinrs123456789ABCDEF";
    private final long jwtExpirationMs = 3600000; // 1 hour
    private final long refreshExpirationMs = 86400000; // 1 day
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();

        // Inject default field values
        ReflectionTestUtils.setField(jwtService, "jwtSecret", jwtSecret);
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", jwtExpirationMs);
        ReflectionTestUtils.setField(jwtService, "refreshExpirationMs", refreshExpirationMs);
    }

    @Test
    void testGenerateAndParseAccessToken() {
        String token = jwtService.generateAccessToken("user123");
        assertNotNull(token);

        String userId = jwtService.getUserIdFromToken(token);
        assertEquals("user123", userId);

        assertTrue(jwtService.validateToken(token));
    }

    @Test
    void testGenerateAndParseRefreshToken() {
        String token = jwtService.generateRefreshToken("user123");
        assertNotNull(token);

        String userId = jwtService.getUserIdFromToken(token);
        assertEquals("user123", userId);

        assertTrue(jwtService.validateToken(token));
    }

    @Test
    void testValidateTokenThrowsExpiredException() throws InterruptedException {
        // Override expiration for this test
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", 1L);

        String token = jwtService.generateAccessToken("user123");

        // Wait for token to expire
        Thread.sleep(5);

        JwtTokenExpiredException exception = assertThrows(
                JwtTokenExpiredException.class,
                () -> jwtService.validateToken(token)
        );

        assertEquals("JWT token has expired", exception.getMessage());
    }

    @Test
    void testValidateTokenThrowsMalformedException() {
        String invalidToken = "invalid.jwt.token";

        InvalidJwtTokenException exception = assertThrows(
                InvalidJwtTokenException.class,
                () -> jwtService.validateToken(invalidToken)
        );

        assertEquals("JWT token is malformed", exception.getMessage());
    }
}
