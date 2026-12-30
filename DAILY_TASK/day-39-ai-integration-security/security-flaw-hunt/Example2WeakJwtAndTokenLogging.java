/*
 * ISOLATED EDUCATIONAL EXAMPLE — DO NOT COPY INTO PRODUCTION CODE.
 * Excluded from Maven compilation via <exclude>day-39-ai-integration-security/**</exclude>.
 */
package securityflawhunt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

public class Example2WeakJwtAndTokenLogging {

    private static final Logger log = LoggerFactory.getLogger(Example2WeakJwtAndTokenLogging.class);

    // FLAW 1 & FLAW 2: Hard-coded, weak signing secret (< 256 bits)
    private static final String HARDCODED_SECRET = "secret123";

    public String createInsecureToken(String username, String role) {
        SecretKey key = Keys.hmacShaKeyFor(HARDCODED_SECRET.getBytes(StandardCharsets.UTF_8));

        // FLAW 3 & FLAW 4: No expiration (exp), no issuer (iss), no jti (cannot revoke on logout)
        String token = Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .signWith(key)
                .compact();

        // FLAW 5: Logging the raw authentication token leaks live credentials into logs!
        log.info("Generated JWT token for user {}: {}", username, token);
        return token;
    }

    public String extractUsernameWithoutVerifyingSignature(String bearerToken) {
        // FLAW 6: Decoding the JWT payload directly without verifying signature or expiration!
        log.debug("Parsing incoming bearer token: {}", bearerToken);
        String[] parts = bearerToken.split("\\.");
        if (parts.length < 2) {
            return null;
        }
        return new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
    }
}
