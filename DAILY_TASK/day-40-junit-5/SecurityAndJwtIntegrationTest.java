package com.example.booksapi.integration;

import com.example.booksapi.config.JwtProperties;
import com.example.booksapi.model.Author;
import com.example.booksapi.model.Book;
import com.example.booksapi.model.Role;
import com.example.booksapi.model.User;
import com.example.booksapi.repository.AuthorRepository;
import com.example.booksapi.repository.BookRepository;
import com.example.booksapi.repository.BorrowRecordRepository;
import com.example.booksapi.repository.RefreshTokenRepository;
import com.example.booksapi.repository.RevokedAccessTokenRepository;
import com.example.booksapi.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Days 37 & 38 — Spring Security, RBAC, JWT, Refresh Rotation, Logout & IDOR Integration Tests")
class SecurityAndJwtIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private RefreshTokenRepository refreshTokenRepository;
    @Autowired private RevokedAccessTokenRepository revokedAccessTokenRepository;
    @Autowired private BorrowRecordRepository borrowRecordRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private AuthorRepository authorRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtProperties jwtProperties;

    private Book seededBook;

    @BeforeEach
    void setUp() {
        borrowRecordRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        revokedAccessTokenRepository.deleteAll();
        userRepository.deleteAll();
        bookRepository.deleteAll();
        authorRepository.deleteAll();

        Author seededAuthor = authorRepository.save(new Author("R. K. Narayan", "Indian writer"));
        seededBook = bookRepository.save(new Book("Malgudi Days", "9788185986005", "Fiction", 1943, seededAuthor, 3));

        userRepository.save(new User("alice", "alice@example.com", passwordEncoder.encode("Alice@123"), Role.USER));
        userRepository.save(new User("bob", "bob@example.com", passwordEncoder.encode("Bob@1234"), Role.USER));
        userRepository.save(new User("admin", "admin@example.com", passwordEncoder.encode("Admin@123"), Role.ADMIN));
    }

    private JsonNode login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    @Test
    @DisplayName("Registration stores BCrypt password hash and ignores any privilege escalation attempt")
    void register_storesBcryptHashAndForcesUserRole() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newreader\",\"email\":\"new@example.com\",\"password\":\"Reader@123\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());

        User saved = userRepository.findByUsernameIgnoreCase("newreader").orElseThrow();
        assertThat(saved.getPasswordHash()).isNotEqualTo("Reader@123");
        assertThat(saved.getPasswordHash()).startsWith("$2");
        assertThat(passwordEncoder.matches("Reader@123", saved.getPasswordHash())).isTrue();
        assertThat(saved.getRole()).isEqualTo(Role.USER);
    }

    @Test
    @DisplayName("Unauthenticated access to protected endpoints returns custom 401 JSON")
    void unauthenticatedAccess_returns401Json() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("Login with invalid credentials returns 401 JSON")
    void login_invalidCredentials_returns401() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"WrongPass\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("RBAC: USER can read books, gets 403 on ADMIN endpoints; ADMIN succeeds")
    void rbac_enforcedForUserAndAdmin() throws Exception {
        String userToken = login("alice", "Alice@123").get("accessToken").asText();
        String adminToken = login("admin", "Admin@123").get("accessToken").asText();

        mockMvc.perform(get("/api/books")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Malgudi Days"));

        mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"));

        mockMvc.perform(post("/api/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"SciFi\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(post("/api/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"SciFi\",\"description\":\"Science fiction\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Access token expires in 300s (5 minutes); expired and tampered JWTs are rejected with 401")
    void jwt_validatesExpirationAndTampering() throws Exception {
        JsonNode tokens = login("alice", "Alice@123");
        assertThat(tokens.get("expiresIn").asLong()).isEqualTo(300L);
        String validJwt = tokens.get("accessToken").asText();

        String[] parts = validJwt.split("\\.");
        String forgedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"admin\",\"roles\":[\"ROLE_ADMIN\"]}".getBytes(StandardCharsets.UTF_8));
        String tampered = parts[0] + "." + forgedPayload + "." + parts[2];

        mockMvc.perform(get("/api/books")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tampered))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid or tampered access token."));

        var key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
        String expired = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject("alice")
                .issuer(jwtProperties.getIssuer())
                .issuedAt(Date.from(Instant.now().minusSeconds(600)))
                .expiration(Date.from(Instant.now().minusSeconds(300)))
                .claim("roles", List.of("ROLE_USER"))
                .signWith(key, Jwts.SIG.HS256)
                .compact();

        mockMvc.perform(get("/api/books")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + expired))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Access token has expired."));
    }

    @Test
    @DisplayName("Refresh rotation issues new tokens; revoked refresh token and logged-out access token are rejected")
    void refreshRotationAndLogoutRevocation_workEndToEnd() throws Exception {
        JsonNode initial = login("alice", "Alice@123");
        String refresh1 = initial.get("refreshToken").asText();

        MvcResult refreshRes = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh1 + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresIn").value(300))
                .andReturn();
        JsonNode rotated = objectMapper.readTree(refreshRes.getResponse().getContentAsString());
        String refresh2 = rotated.get("refreshToken").asText();
        assertThat(refresh2).isNotEqualTo(refresh1);

        // Replaying old refresh1 returns 401 and revokes all active sessions (including refresh2)
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh1 + "\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh2 + "\"}"))
                .andExpect(status().isUnauthorized());

        // Clean login + logout flow
        JsonNode fresh = login("alice", "Alice@123");
        String freshAccess = fresh.get("accessToken").asText();
        String freshRefresh = fresh.get("refreshToken").asText();

        mockMvc.perform(post("/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + freshAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + freshRefresh + "\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/books")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + freshAccess))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Access token has been revoked."));

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + freshRefresh + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("IDOR prevention: Bob cannot read or return Alice's borrow record; ADMIN can read it")
    void ownershipChecks_preventIdorAcrossUsers() throws Exception {
        String aliceToken = login("alice", "Alice@123").get("accessToken").asText();
        String bobToken = login("bob", "Bob@1234").get("accessToken").asText();
        String adminToken = login("admin", "Admin@123").get("accessToken").asText();

        MvcResult borrowed = mockMvc.perform(post("/api/books/" + seededBook.getId() + "/borrows")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"borrowerName\":\"alice\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long borrowId = objectMapper.readTree(borrowed.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/borrows/" + borrowId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(borrowId));

        mockMvc.perform(get("/api/borrows/" + borrowId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + bobToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(post("/api/books/" + seededBook.getId() + "/returns")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"borrowerName\":\"alice\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/books/" + seededBook.getId() + "/borrows")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + bobToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/borrows/" + borrowId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/books/" + seededBook.getId() + "/borrows")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());
    }
}
