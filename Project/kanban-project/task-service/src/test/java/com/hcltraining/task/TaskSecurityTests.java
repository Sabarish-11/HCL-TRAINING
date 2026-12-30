package com.hcltraining.task;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskSecurityTests {
    @Autowired private MockMvc mockMvc;

    @Test
    void unauthenticatedTaskRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/501"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void userCanReadButCannotDelete() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/501"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/v1/tasks/501"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanDelete() throws Exception {
        mockMvc.perform(delete("/api/v1/tasks/501"))
                .andExpect(status().isNotFound());
    }

    @Test
    void malformedExpiredUnsignedAndMissingExpiryTokensReturn401() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/501").header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());

        String wrongSignedToken = Jwts.builder()
                .subject("wrong-user")
                .claim("role", "USER")
                .expiration(Date.from(Instant.now().plusSeconds(300)))
                .signWith(Keys.hmacShaKeyFor(
                        "wrong-secret-key-that-is-at-least-32-bytes".getBytes(StandardCharsets.UTF_8)))
                .compact();
        mockMvc.perform(get("/api/v1/tasks/501").header("Authorization", "Bearer " + wrongSignedToken))
                .andExpect(status().isUnauthorized());

        String expiredToken = Jwts.builder()
                .subject("expired-user")
                .claim("role", "USER")
                .expiration(Date.from(Instant.now().minusSeconds(30)))
                .signWith(Keys.hmacShaKeyFor(
                        "test-only-secret-key-that-is-at-least-32-bytes-long".getBytes(StandardCharsets.UTF_8)))
                .compact();
        mockMvc.perform(get("/api/v1/tasks/501").header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());

        String missingExpiryToken = Jwts.builder()
                .subject("missing-expiry")
                .claim("role", "USER")
                .signWith(Keys.hmacShaKeyFor(
                        "test-only-secret-key-that-is-at-least-32-bytes-long".getBytes(StandardCharsets.UTF_8)))
                .compact();
        mockMvc.perform(get("/api/v1/tasks/501").header("Authorization", "Bearer " + missingExpiryToken))
                .andExpect(status().isUnauthorized());
    }
}
