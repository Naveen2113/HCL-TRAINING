package com.hcl.assignment7.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private static final String TEST_SECRET_PLAIN =
            "UnitTestSecretKeyForJwtValidationMustBeAtLeast32BytesLong!";
    private static final String TEST_SECRET_BASE64 =
            Base64.getEncoder().encodeToString(TEST_SECRET_PLAIN.getBytes(StandardCharsets.UTF_8));
    private static final String OTHER_SECRET_BASE64 =
            Base64.getEncoder().encodeToString(
                    "DifferentSecretKeyUsedToVerifyTamperedSignatureRejection!".getBytes(StandardCharsets.UTF_8)
            );
    private static final String ISSUER = "hcl-assignment7-unit";

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret(TEST_SECRET_BASE64);
        properties.setExpirationMs(60_000L);
        properties.setIssuer(ISSUER);
        jwtUtil = new JwtUtil(properties);
    }

    @Test
    @DisplayName("Should generate a valid JWT containing username, role, issuer, and expiration")
    void shouldGenerateAndParseValidToken() {
        String token = jwtUtil.generateToken("student", "STUDENT");

        assertThat(token).isNotBlank();
        assertThat(jwtUtil.extractUsername(token)).isEqualTo("student");
        assertThat(jwtUtil.extractRole(token)).isEqualTo("STUDENT");
        assertThat(jwtUtil.extractExpiration(token)).isAfter(Instant.now());
        assertThat(jwtUtil.isTokenValid(token, "student")).isTrue();
        assertThat(jwtUtil.isTokenValid(token, "other")).isFalse();
    }

    @Test
    @DisplayName("Should reject a secret shorter than 256 bits")
    void shouldRejectShortSecret() {
        JwtProperties shortProps = new JwtProperties();
        shortProps.setSecret(Base64.getEncoder().encodeToString("too-short".getBytes(StandardCharsets.UTF_8)));
        shortProps.setExpirationMs(60_000L);
        shortProps.setIssuer(ISSUER);

        assertThatThrownBy(() -> new JwtUtil(shortProps))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("32 bytes");
    }

    @Test
    @DisplayName("Should reject a token whose payload has been tampered with")
    void shouldRejectTamperedToken() {
        String validToken = jwtUtil.generateToken("student", "STUDENT");
        String[] parts = validToken.split("\\.");
        // Tamper with payload: replace STUDENT role with ADMIN in Base64URL
        String tamperedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(
                        new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8)
                                .replace("STUDENT", "ADMIN")
                                .getBytes(StandardCharsets.UTF_8)
                );
        String tamperedToken = parts[0] + "." + tamperedPayload + "." + parts[2];

        assertThatThrownBy(() -> jwtUtil.parseAndValidateClaims(tamperedToken))
                .isInstanceOf(SignatureException.class);
        assertThat(jwtUtil.isTokenValid(tamperedToken, "student")).isFalse();
    }

    @Test
    @DisplayName("Should reject a token signed with a different secret key")
    void shouldRejectTokenSignedWithDifferentKey() {
        JwtProperties otherProps = new JwtProperties();
        otherProps.setSecret(OTHER_SECRET_BASE64);
        otherProps.setExpirationMs(60_000L);
        otherProps.setIssuer(ISSUER);
        JwtUtil otherJwtUtil = new JwtUtil(otherProps);

        String forgedToken = otherJwtUtil.generateToken("admin", "ADMIN");

        assertThatThrownBy(() -> jwtUtil.parseAndValidateClaims(forgedToken))
                .isInstanceOf(SignatureException.class);
        assertThat(jwtUtil.isTokenValid(forgedToken, "admin")).isFalse();
    }

    @Test
    @DisplayName("Should reject an expired token")
    void shouldRejectExpiredToken() {
        SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(TEST_SECRET_BASE64));
        Instant past = Instant.now().minusSeconds(120);
        String expiredToken = Jwts.builder()
                .subject("student")
                .issuer(ISSUER)
                .claim("role", "STUDENT")
                .issuedAt(Date.from(past.minusSeconds(60)))
                .expiration(Date.from(past))
                .signWith(key)
                .compact();

        assertThatThrownBy(() -> jwtUtil.parseAndValidateClaims(expiredToken))
                .isInstanceOf(ExpiredJwtException.class);
        assertThat(jwtUtil.isTokenValid(expiredToken, "student")).isFalse();
    }

    @Test
    @DisplayName("Should reject a token with the wrong issuer")
    void shouldRejectWrongIssuer() {
        JwtProperties otherIssuerProps = new JwtProperties();
        otherIssuerProps.setSecret(TEST_SECRET_BASE64);
        otherIssuerProps.setExpirationMs(60_000L);
        otherIssuerProps.setIssuer("untrusted-issuer");
        JwtUtil otherIssuerUtil = new JwtUtil(otherIssuerProps);

        String token = otherIssuerUtil.generateToken("student", "STUDENT");

        assertThatThrownBy(() -> jwtUtil.parseAndValidateClaims(token))
                .isInstanceOf(JwtException.class);
        assertThat(jwtUtil.isTokenValid(token, "student")).isFalse();
    }

    @Test
    @DisplayName("Should reject a malformed token")
    void shouldRejectMalformedToken() {
        assertThatThrownBy(() -> jwtUtil.parseAndValidateClaims("not.a.jwt"))
                .isInstanceOf(JwtException.class);
        assertThat(jwtUtil.isTokenValid("garbage", "student")).isFalse();
    }
}
