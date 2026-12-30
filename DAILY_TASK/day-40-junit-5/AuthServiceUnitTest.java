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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService — Mockito Unit Tests")
class AuthServiceUnitTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private RevokedAccessTokenRepository revokedAccessTokenRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setAccessTokenExpirationMs(300_000L);
        properties.setRefreshTokenExpirationMs(604_800_000L);
        authService = new AuthService(
                userRepository, refreshTokenRepository, revokedAccessTokenRepository,
                passwordEncoder, authenticationManager, jwtService, properties);
    }

    @Test
    @DisplayName("Register hashes password with BCrypt and always forces Role.USER")
    void register_hashesPasswordAndAssignsUserRole() {
        RegisterRequest request = new RegisterRequest("asha", "ASHA@Example.com", "StrongPass@1");
        when(userRepository.existsByUsernameIgnoreCase("asha")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass@1")).thenReturn("$2a$10$hashedPassword");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            ReflectionTestUtils.setField(u, "id", 1L);
            return u;
        });

        UserResponse response = authService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(captor.capture());
        User saved = captor.getValue();
        assertAll(
                () -> assertEquals("$2a$10$hashedPassword", saved.getPasswordHash()),
                () -> assertNotEquals("StrongPass@1", saved.getPasswordHash()),
                () -> assertEquals(Role.USER, saved.getRole()),
                () -> assertEquals("asha@example.com", response.email()),
                () -> assertEquals("USER", response.role())
        );
    }

    @Test
    @DisplayName("Register rejects duplicate username with DuplicateResourceException")
    void register_duplicateUsername_throwsConflict() {
        when(userRepository.existsByUsernameIgnoreCase("asha")).thenReturn(true);
        assertThrows(DuplicateResourceException.class,
                () -> authService.register(new RegisterRequest("asha", "a@example.com", "StrongPass@1")));
    }

    @Test
    @DisplayName("Login authenticates via AuthenticationManager and issues 5-min access + refresh token")
    void login_validCredentials_returnsTokens() {
        User user = new User("asha", "asha@example.com", "$2a$10$hash", Role.USER);
        ReflectionTestUtils.setField(user, "id", 5L);
        CustomUserDetails principal = new CustomUserDetails(user);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(principal)).thenReturn("signed.jwt.token");
        when(jwtService.getAccessTokenExpirationSeconds()).thenReturn(300L);
        when(refreshTokenRepository.saveAndFlush(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse response = authService.login(new LoginRequest("asha", "StrongPass@1"));

        assertAll(
                () -> assertEquals("Bearer", response.tokenType()),
                () -> assertEquals("signed.jwt.token", response.accessToken()),
                () -> assertEquals(300L, response.expiresIn()),
                () -> assertNotNull(response.refreshToken()),
                () -> assertEquals(List.of("ROLE_USER"), response.roles())
        );
    }

    @Test
    @DisplayName("Refresh rotates token: revokes old token and returns brand new refresh token")
    void refresh_validToken_rotatesToken() {
        User user = new User("asha", "asha@example.com", "$2a$10$hash", Role.USER);
        ReflectionTestUtils.setField(user, "id", 5L);
        String oldRaw = "old-refresh-token";
        RefreshToken stored = new RefreshToken(AuthService.sha256Hex(oldRaw), user, Instant.now().plusSeconds(3600));

        when(refreshTokenRepository.findByTokenHash(AuthService.sha256Hex(oldRaw))).thenReturn(Optional.of(stored));
        when(refreshTokenRepository.saveAndFlush(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateAccessToken(any(CustomUserDetails.class))).thenReturn("new.jwt.token");
        when(jwtService.getAccessTokenExpirationSeconds()).thenReturn(300L);

        AuthResponse response = authService.refresh(new RefreshTokenRequest(oldRaw));

        assertAll(
                () -> assertTrue(stored.isRevoked()),
                () -> assertNotNull(stored.getReplacedByTokenHash()),
                () -> assertNotEquals(oldRaw, response.refreshToken()),
                () -> assertEquals("new.jwt.token", response.accessToken())
        );
    }

    @Test
    @DisplayName("Replaying a revoked refresh token triggers global session revocation for that user")
    void refresh_revokedToken_revokesAllUserSessions() {
        User user = new User("asha", "asha@example.com", "$2a$10$hash", Role.USER);
        ReflectionTestUtils.setField(user, "id", 7L);
        String raw = "replayed-token";
        RefreshToken stored = new RefreshToken(AuthService.sha256Hex(raw), user, Instant.now().plusSeconds(3600));
        stored.revoke("replacement-hash");

        when(refreshTokenRepository.findByTokenHash(AuthService.sha256Hex(raw))).thenReturn(Optional.of(stored));

        assertThrows(InvalidTokenException.class, () -> authService.refresh(new RefreshTokenRequest(raw)));
        verify(refreshTokenRepository).revokeAllActiveByUserId(eq(7L), any(Instant.class));
    }

    @Test
    @DisplayName("Logout revokes both refresh token and access token jti")
    void logout_revokesRefreshAndAccessTokens() {
        User user = new User("asha", "asha@example.com", "$2a$10$hash", Role.USER);
        String rawRefresh = "active-refresh";
        RefreshToken stored = new RefreshToken(AuthService.sha256Hex(rawRefresh), user, Instant.now().plusSeconds(3600));
        Claims claims = mock(Claims.class);

        when(refreshTokenRepository.findByTokenHash(AuthService.sha256Hex(rawRefresh))).thenReturn(Optional.of(stored));
        when(jwtService.parseAndValidate("access.jwt")).thenReturn(claims);
        when(jwtService.extractJti(claims)).thenReturn("jti-123");
        when(jwtService.extractExpiration(claims)).thenReturn(Instant.now().plusSeconds(250));
        when(revokedAccessTokenRepository.existsByJti("jti-123")).thenReturn(false);

        authService.logout(new LogoutRequest(rawRefresh), "Bearer access.jwt");

        assertTrue(stored.isRevoked());
        verify(revokedAccessTokenRepository).saveAndFlush(any(RevokedAccessToken.class));
    }
}
