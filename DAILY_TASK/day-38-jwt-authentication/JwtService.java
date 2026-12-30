package com.example.booksapi.security;

import com.example.booksapi.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Generates and validates HS256-signed JWT access tokens.
 * Access tokens expire after exactly 5 minutes by default ({@code 300_000 ms}) and include
 * {@code sub}, {@code uid}, {@code roles}, {@code jti}, {@code iss}, {@code iat}, and {@code exp}.
 * Raw token strings are never logged.
 */
@Service
public class JwtService {

    public static final int MIN_SECRET_BYTES = 32; // 256 bits required for HS256
    private static final String CLAIM_USER_ID = "uid";
    private static final String CLAIM_ROLES = "roles";

    private final SecretKey signingKey;
    private final String issuer;
    private final long accessTokenExpirationMs;
    private final Clock clock;

    @Autowired
    public JwtService(JwtProperties properties) {
        this(properties, Clock.systemUTC());
    }

    JwtService(JwtProperties properties, Clock clock) {
        if (properties.getSecret() == null || properties.getSecret().isBlank()) {
            throw new IllegalStateException("JWT secret (app.jwt.secret / JWT_SECRET) must be configured.");
        }
        byte[] keyBytes = decodeSecret(properties.getSecret().trim());
        if (keyBytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "JWT secret must be at least " + MIN_SECRET_BYTES + " bytes (256 bits) for HS256.");
        }
        if (properties.getAccessTokenExpirationMs() <= 0) {
            throw new IllegalStateException("JWT access token expiration must be positive.");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.issuer = properties.getIssuer();
        this.accessTokenExpirationMs = properties.getAccessTokenExpirationMs();
        this.clock = clock;
    }

    public String generateAccessToken(CustomUserDetails userDetails) {
        Instant now = clock.instant();
        Instant expiry = now.plusMillis(accessTokenExpirationMs);
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return Jwts.builder()
                .header().type("JWT").and()
                .id(UUID.randomUUID().toString())
                .subject(userDetails.getUsername())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .claim(CLAIM_USER_ID, userDetails.getId())
                .claim(CLAIM_ROLES, roles)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public Claims parseAndValidate(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .clock(() -> Date.from(clock.instant()))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (claims.getSubject() == null || claims.getSubject().isBlank()) {
            throw new JwtException("JWT missing required subject claim");
        }
        if (claims.getId() == null || claims.getId().isBlank()) {
            throw new JwtException("JWT missing required jti claim");
        }
        if (claims.getExpiration() == null) {
            throw new JwtException("JWT missing required expiration claim");
        }
        return claims;
    }

    public String extractUsername(Claims claims) {
        return claims.getSubject();
    }

    public String extractJti(Claims claims) {
        return claims.getId();
    }

    public Instant extractExpiration(Claims claims) {
        return claims.getExpiration().toInstant();
    }

    public long getAccessTokenExpirationSeconds() {
        return accessTokenExpirationMs / 1000L;
    }

    private byte[] decodeSecret(String rawSecret) {
        if (rawSecret.startsWith("base64:")) {
            return Decoders.BASE64.decode(rawSecret.substring("base64:".length()));
        }
        return rawSecret.getBytes(StandardCharsets.UTF_8);
    }
}
