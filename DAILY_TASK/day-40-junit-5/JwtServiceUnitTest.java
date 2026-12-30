package com.example.booksapi.security;

import com.example.booksapi.config.JwtProperties;
import com.example.booksapi.model.Role;
import com.example.booksapi.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("JwtService — Token Structure, 5-Min Expiry, Signature & Key Validation")
class JwtServiceUnitTest {

    private static final String VALID_SECRET = "unit-test-jwt-secret-key-with-more-than-32-bytes-length";
    private static final Instant FIXED_NOW = Instant.parse("2026-12-30T10:00:00Z");

    private JwtProperties validProperties() {
        JwtProperties props = new JwtProperties();
        props.setSecret(VALID_SECRET);
        props.setIssuer("books-api");
        props.setAccessTokenExpirationMs(300_000L);
        return props;
    }

    private CustomUserDetails sampleUser() {
        User user = new User("asha", "asha@example.com", "$2a$10$hash", Role.USER);
        ReflectionTestUtils.setField(user, "id", 42L);
        return new CustomUserDetails(user);
    }

    @Test
    @DisplayName("Generated access token has 3 JWT parts, subject, roles, jti, issuer, and exactly 5-minute expiry")
    void generateAccessToken_containsRequiredClaimsAndFiveMinuteExpiry() {
        Clock fixedClock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
        JwtService jwtService = new JwtService(validProperties(), fixedClock);
        String token = jwtService.generateAccessToken(sampleUser());
        Claims claims = jwtService.parseAndValidate(token);

        assertAll(
                () -> assertEquals(3, token.split("\\.").length),
                () -> assertEquals("asha", jwtService.extractUsername(claims)),
                () -> assertEquals("books-api", claims.getIssuer()),
                () -> assertEquals(List.of("ROLE_USER"), claims.get("roles", List.class)),
                () -> assertNotNull(jwtService.extractJti(claims)),
                () -> assertEquals(FIXED_NOW.plusSeconds(300), jwtService.extractExpiration(claims)),
                () -> assertEquals(300L, jwtService.getAccessTokenExpirationSeconds())
        );
    }

    @Test
    @DisplayName("Expired access token is rejected after 5 minutes")
    void parseAndValidate_expiredToken_throwsExpiredJwtException() {
        Clock issueClock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
        Clock expiredClock = Clock.offset(issueClock, Duration.ofSeconds(301));
        JwtService issuer = new JwtService(validProperties(), issueClock);
        JwtService validator = new JwtService(validProperties(), expiredClock);
        String token = issuer.generateAccessToken(sampleUser());
        assertThrows(ExpiredJwtException.class, () -> validator.parseAndValidate(token));
    }

    @Test
    @DisplayName("Tampered JWT payload is rejected with JwtException")
    void parseAndValidate_tamperedPayload_throwsJwtException() {
        JwtService jwtService = new JwtService(validProperties(), Clock.fixed(FIXED_NOW, ZoneOffset.UTC));
        String token = jwtService.generateAccessToken(sampleUser());
        String[] parts = token.split("\\.");
        String forgedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"admin\",\"roles\":[\"ROLE_ADMIN\"]}".getBytes());
        String tampered = parts[0] + "." + forgedPayload + "." + parts[2];
        assertThrows(JwtException.class, () -> jwtService.parseAndValidate(tampered));
    }

    @Test
    @DisplayName("Token signed with a different key is rejected")
    void parseAndValidate_wrongSigningKey_throwsJwtException() {
        JwtProperties otherProps = validProperties();
        otherProps.setSecret("another-completely-different-secret-key-at-least-32-bytes");
        JwtService attacker = new JwtService(otherProps, Clock.fixed(FIXED_NOW, ZoneOffset.UTC));
        JwtService verifier = new JwtService(validProperties(), Clock.fixed(FIXED_NOW, ZoneOffset.UTC));
        String forged = attacker.generateAccessToken(sampleUser());
        assertThrows(JwtException.class, () -> verifier.parseAndValidate(forged));
    }

    @Test
    @DisplayName("Weak signing key shorter than 32 bytes or blank secret is rejected at startup")
    void constructor_weakOrBlankSecret_throwsIllegalStateException() {
        JwtProperties weak = validProperties();
        weak.setSecret("too-short-secret");
        JwtProperties blank = validProperties();
        blank.setSecret("   ");

        assertAll(
                () -> {
                    IllegalStateException ex = assertThrows(IllegalStateException.class, () -> new JwtService(weak));
                    assertTrue(ex.getMessage().contains("32 bytes"));
                },
                () -> assertThrows(IllegalStateException.class, () -> new JwtService(blank))
        );
    }
}
