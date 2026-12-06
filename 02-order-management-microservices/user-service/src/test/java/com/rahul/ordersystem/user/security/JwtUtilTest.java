package com.rahul.ordersystem.user.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private static final String SECRET = "unit-test-secret-unit-test-secret-1234";

    @Test
    void generatedToken_containsUserIdAndRole() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 60);

        Claims claims = jwtUtil.parse(jwtUtil.generate(42L, "USER"));

        assertEquals("42", claims.getSubject());
        assertEquals("USER", claims.get("role", String.class));
    }

    @Test
    void tokenSignedWithDifferentSecret_isRejected() {
        String token = new JwtUtil(SECRET, 60).generate(1L, "USER");
        JwtUtil other = new JwtUtil("another-secret-another-secret-another-1", 60);

        assertThrows(JwtException.class, () -> other.parse(token));
    }

    @Test
    void expiredToken_isRejected() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, -1);

        String token = jwtUtil.generate(1L, "USER");

        assertThrows(JwtException.class, () -> jwtUtil.parse(token));
    }
}
