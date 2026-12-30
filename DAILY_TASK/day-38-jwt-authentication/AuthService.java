package com.example.booksapi.service;

import com.example.booksapi.config.JwtProperties;
import com.example.booksapi.dto.AuthResponse;
import com.example.booksapi.dto.LoginRequest;
import com.example.booksapi.dto.LogoutRequest;
import com.example.booksapi.dto.RefreshTokenRequest;
import com.example.booksapi.dto.RegisterRequest;
import com.example.booksapi.dto.UserResponse;
import com.example.booksapi.exception.DuplicateResourceException;
import com.example.booksapi.exception.InvalidTokenException;
import com.example.booksapi.exception.ResourceNotFoundException;
import com.example.booksapi.model.RefreshToken;
import com.example.booksapi.model.RevokedAccessToken;
import com.example.booksapi.model.Role;
import com.example.booksapi.model.User;
import com.example.booksapi.repository.RefreshTokenRepository;
import com.example.booksapi.repository.RevokedAccessTokenRepository;
import com.example.booksapi.repository.UserRepository;
import com.example.booksapi.security.CustomUserDetails;
import com.example.booksapi.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

@Service
public class AuthService {

    private static final int REFRESH_TOKEN_BYTES = 48;
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final RevokedAccessTokenRepository revokedAccessTokens;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(UserRepository users,
                       RefreshTokenRepository refreshTokens,
                       RevokedAccessTokenRepository revokedAccessTokens,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       JwtProperties jwtProperties) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.revokedAccessTokens = revokedAccessTokens;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (users.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateResourceException("Username '" + username + "' is already taken.");
        }
        if (users.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email '" + email + "' is already registered.");
        }

        String hash = passwordEncoder.encode(request.password());
        User saved = users.saveAndFlush(new User(username, email, hash, Role.USER));
        log.info("Registered new USER account id={}", saved.getId());
        return toUserResponse(saved);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password()));
        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = users.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String accessToken = jwtService.generateAccessToken(principal);
        String rawRefreshToken = issueRefreshToken(user);

        List<String> roles = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return new AuthResponse(
                "Bearer",
                accessToken,
                jwtService.getAccessTokenExpirationSeconds(),
                rawRefreshToken,
                principal.getUsername(),
                roles);
    }

    @Transactional(noRollbackFor = InvalidTokenException.class)
    public AuthResponse refresh(RefreshTokenRequest request) {
        String rawToken = request.refreshToken().trim();
        String tokenHash = sha256Hex(rawToken);
        Instant now = Instant.now();

        RefreshToken stored = refreshTokens.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token."));

        if (stored.isRevoked()) {
            refreshTokens.revokeAllActiveByUserId(stored.getUser().getId(), now);
            log.warn("Detected reuse of revoked refresh token for userId={}; revoked all active sessions",
                    stored.getUser().getId());
            throw new InvalidTokenException("Refresh token has been revoked. Please log in again.");
        }
        if (stored.isExpired(now)) {
            stored.revoke(null);
            refreshTokens.saveAndFlush(stored);
            throw new InvalidTokenException("Refresh token has expired. Please log in again.");
        }
        User user = stored.getUser();
        if (!user.isEnabled()) {
            throw new InvalidTokenException("User account is disabled.");
        }

        String newRawRefreshToken = generateOpaqueToken();
        String newHash = sha256Hex(newRawRefreshToken);
        stored.revoke(newHash);
        refreshTokens.saveAndFlush(stored);
        refreshTokens.saveAndFlush(new RefreshToken(newHash, user, now.plusMillis(jwtProperties.getRefreshTokenExpirationMs())));

        CustomUserDetails principal = new CustomUserDetails(user);
        String newAccessToken = jwtService.generateAccessToken(principal);
        List<String> roles = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return new AuthResponse(
                "Bearer",
                newAccessToken,
                jwtService.getAccessTokenExpirationSeconds(),
                newRawRefreshToken,
                principal.getUsername(),
                roles);
    }

    @Transactional
    public void logout(LogoutRequest request, String authorizationHeader) {
        Instant now = Instant.now();
        revokedAccessTokens.deleteExpired(now);

        if (request != null && request.refreshToken() != null && !request.refreshToken().isBlank()) {
            String hash = sha256Hex(request.refreshToken().trim());
            refreshTokens.findByTokenHash(hash).ifPresent(rt -> {
                if (!rt.isRevoked()) {
                    rt.revoke(null);
                    refreshTokens.saveAndFlush(rt);
                }
            });
        }

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String accessToken = authorizationHeader.substring("Bearer ".length()).trim();
            if (!accessToken.isEmpty()) {
                try {
                    Claims claims = jwtService.parseAndValidate(accessToken);
                    String jti = jwtService.extractJti(claims);
                    Instant expiresAt = jwtService.extractExpiration(claims);
                    if (!revokedAccessTokens.existsByJti(jti)) {
                        revokedAccessTokens.saveAndFlush(new RevokedAccessToken(jti, expiresAt));
                    }
                } catch (JwtException | IllegalArgumentException ignored) {
                    // Already invalid or expired
                }
            }
        }
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(CustomUserDetails principal) {
        User user = users.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return users.findAll().stream().map(this::toUserResponse).toList();
    }

    @Transactional
    public UserResponse updateRole(Long userId, Role role) {
        User user = users.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.setRole(role);
        return toUserResponse(users.saveAndFlush(user));
    }

    private String issueRefreshToken(User user) {
        String rawToken = generateOpaqueToken();
        String hash = sha256Hex(rawToken);
        Instant expiresAt = Instant.now().plusMillis(jwtProperties.getRefreshTokenExpirationMs());
        refreshTokens.saveAndFlush(new RefreshToken(hash, user, expiresAt));
        return rawToken;
    }

    private String generateOpaqueToken() {
        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                user.isEnabled());
    }
}
