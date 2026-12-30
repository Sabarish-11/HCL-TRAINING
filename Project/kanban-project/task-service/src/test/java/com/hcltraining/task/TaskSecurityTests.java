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
import java.util.UUID;
import com.hcltraining.task.security.AccessRevocationLookup;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.mockito.Mockito.when;
import com.hcltraining.task.entity.TaskEntity;
import com.hcltraining.task.model.TaskPriority;
import com.hcltraining.task.model.TaskStatus;
import com.hcltraining.task.repository.TaskRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class TaskSecurityTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private TaskRepository taskRepository;
    @MockitoBean private AccessRevocationLookup revocationLookup;

    private String accessToken(String username, String role) {
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .claim("token_type", "access")
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(300)))
                .signWith(Keys.hmacShaKeyFor(
                        "test-only-secret-key-that-is-at-least-32-bytes-long".getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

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
                .claim("token_type", "access")
                .id(UUID.randomUUID().toString())
                .expiration(Date.from(Instant.now().plusSeconds(300)))
                .signWith(Keys.hmacShaKeyFor(
                        "wrong-secret-key-that-is-at-least-32-bytes".getBytes(StandardCharsets.UTF_8)))
                .compact();
        mockMvc.perform(get("/api/v1/tasks/501").header("Authorization", "Bearer " + wrongSignedToken))
                .andExpect(status().isUnauthorized());

        String expiredToken = Jwts.builder()
                .subject("expired-user")
                .claim("role", "USER")
                .claim("token_type", "access")
                .id(UUID.randomUUID().toString())
                .expiration(Date.from(Instant.now().minusSeconds(30)))
                .signWith(Keys.hmacShaKeyFor(
                        "test-only-secret-key-that-is-at-least-32-bytes-long".getBytes(StandardCharsets.UTF_8)))
                .compact();
        mockMvc.perform(get("/api/v1/tasks/501").header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());

        String missingExpiryToken = Jwts.builder()
                .subject("missing-expiry")
                .claim("token_type", "access")
                .id(UUID.randomUUID().toString())
                .claim("role", "USER")
                .signWith(Keys.hmacShaKeyFor(
                        "test-only-secret-key-that-is-at-least-32-bytes-long".getBytes(StandardCharsets.UTF_8)))
                .compact();
        mockMvc.perform(get("/api/v1/tasks/501").header("Authorization", "Bearer " + missingExpiryToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ownershipChecksPreventIdorAndAdminCanAccess() throws Exception {
        TaskEntity own = taskRepository.saveAndFlush(new TaskEntity(
                101L, "Own task", "Private", TaskStatus.TODO,
                TaskPriority.MEDIUM, null, "alice"));
        TaskEntity other = taskRepository.saveAndFlush(new TaskEntity(
                101L, "Other task", "Private", TaskStatus.TODO,
                TaskPriority.MEDIUM, null, "bob"));

        mockMvc.perform(get("/api/v1/tasks/{taskId}", own.getId())
                        .header("Authorization", "Bearer " + accessToken("alice", "USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerUsername").value("alice"));

        mockMvc.perform(get("/api/v1/tasks/{taskId}", other.getId())
                        .header("Authorization", "Bearer " + accessToken("alice", "USER")))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/tasks/{taskId}", other.getId())
                        .header("Authorization", "Bearer " + accessToken("alice", "USER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/tasks/{taskId}", other.getId())
                        .header("Authorization", "Bearer " + accessToken("admin", "ADMIN")))
                .andExpect(status().isOk());

        String tampered = accessToken("alice", "USER") + "tampered";
        mockMvc.perform(get("/api/v1/tasks/{taskId}", own.getId())
                        .header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void revokedAccessTokenIsRejectedImmediatelyByProtectedEndpoint() throws Exception {
        TaskEntity task = taskRepository.saveAndFlush(new TaskEntity(
                101L, "Logout test", "Logout revocation", TaskStatus.TODO,
                TaskPriority.HIGH, null, "alice"));
        String accessToken = accessToken("alice", "USER");

        when(revocationLookup.isRevoked(org.mockito.ArgumentMatchers.anyString())).thenReturn(false);
        mockMvc.perform(get("/api/v1/tasks/{taskId}", task.getId())
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());

        when(revocationLookup.isRevoked(org.mockito.ArgumentMatchers.anyString())).thenReturn(true);
        mockMvc.perform(get("/api/v1/tasks/{taskId}", task.getId())
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void revocationLookupFailureRejectsProtectedRequest() throws Exception {
        TaskEntity task = taskRepository.saveAndFlush(new TaskEntity(
                101L, "Lookup failure", "Fail closed", TaskStatus.TODO,
                TaskPriority.HIGH, null, "alice"));

        when(revocationLookup.isRevoked(org.mockito.ArgumentMatchers.anyString()))
                .thenThrow(new IllegalStateException("revocation lookup unavailable"));
        mockMvc.perform(get("/api/v1/tasks/{taskId}", task.getId())
                        .header("Authorization", "Bearer " + accessToken("alice", "USER")))
                .andExpect(status().isUnauthorized());
    }
}
