package com.hcl.assignment7.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

/**
 * Utility class responsible for creating, signing, parsing, and validating JWT access tokens.
 */
@Component
public class JwtUtil {

    private static final int MIN_SECRET_BYTES = 32; // 256 bits for HS256
    private static final String ROLE_CLAIM = "role";

    private final SecretKey signingKey;
    private final long expirationMs;
    private final String issuer;

    public JwtUtil(JwtProperties properties) {
        byte[] keyBytes = Decoders.BASE64.decode(properties.getSecret());
        if (keyBytes.length < MIN_SECRET_BYTES) {
            throw new IllegalArgumentException(
                    "JWT secret key must decode to at least " + MIN_SECRET_BYTES + " bytes (256 bits) for HS256"
            );
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = properties.getExpirationMs();
        this.issuer = properties.getIssuer();
    }

    /**
     * Generates a signed JWT containing subject (username), role, issuer, issued-at, and expiration claims.
     */
    public String generateToken(String username, String role) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusMillis(expirationMs);

        return Jwts.builder()
                .subject(username)
                .issuer(issuer)
                .claim(ROLE_CLAIM, role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Parses and verifies the JWT signature, issuer, and expiration claims.
     *
     * @throws JwtException if the token is malformed, unsigned, tampered with, wrong issuer, or expired.
     */
    public Claims parseAndValidateClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token) {
        return parseAndValidateClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return parseAndValidateClaims(token).get(ROLE_CLAIM, String.class);
    }

    public Instant extractExpiration(String token) {
        return parseAndValidateClaims(token).getExpiration().toInstant();
    }

    public boolean isTokenValid(String token, String expectedUsername) {
        try {
            Claims claims = parseAndValidateClaims(token);
            String subject = claims.getSubject();
            Date expiration = claims.getExpiration();
            return subject != null
                    && subject.equals(expectedUsername)
                    && expiration != null
                    && expiration.after(new Date());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public long getExpirationMs() {
        return expirationMs;
    }
}
