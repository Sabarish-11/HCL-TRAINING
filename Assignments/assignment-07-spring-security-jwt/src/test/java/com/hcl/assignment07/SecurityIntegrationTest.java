package com.hcl.assignment07;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "app.jwt.secret-base64=QUJDREVGR0hJSktMTU5PUFFSU1RVVldYWVphYmNkZWYwMTIzNDU2Nzg5MDEyMzQ1Njc4OTA="
})
@AutoConfigureMockMvc
class SecurityIntegrationTest {
    private static final String ADMIN_PASSWORD = "AdminTest!2026";
    private static final String STUDENT_PASSWORD = "StudentTest!2026";
    private static final String TEST_SECRET = "QUJDREVGR0hJSktMTU5PUFFSU1RVVldYWVphYmNkZWYwMTIzNDU2Nzg5MDEyMzQ1Njc4OTA=";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void adminCanLoginAndTokenHasFifteenMinuteLifetime() throws Exception {
        String token = login("admin", ADMIN_PASSWORD);
        var claims = Jwts.parser().verifyWith(testKey(TEST_SECRET)).build()
                .parseSignedClaims(token).getPayload();
        org.assertj.core.api.Assertions.assertThat(claims.getSubject()).isEqualTo("admin");
        org.assertj.core.api.Assertions.assertThat(claims.getExpiration().toInstant())
                .isBetween(Instant.now().plusSeconds(890), Instant.now().plusSeconds(910));
    }

    @Test
    void studentCanLogin() throws Exception {
        login("student", STUDENT_PASSWORD);
    }

    @Test
    void invalidCredentialsReturnUnauthorized() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("admin", "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginIsPublic() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("student", STUDENT_PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void missingTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/students/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void malformedTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/students/me").header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenIsUnauthorized() throws Exception {
        String token = token("student", "ROLE_STUDENT", testKey(TEST_SECRET), Instant.now().minusSeconds(60));
        mockMvc.perform(get("/api/students/me").header("Authorization", bearer(token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidSignatureIsUnauthorized() throws Exception {
        String otherSecret = "YWJjZGVmZ2hpamtsbW5vcHFyc3R1dnd4eXowMTIzNDU2Nzg5YWJjZGVmZ2hpamts";
        String token = token("admin", "ROLE_ADMIN", testKey(otherSecret), Instant.now().plusSeconds(300));
        mockMvc.perform(get("/api/admin/students").header("Authorization", bearer(token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentCanAccessOwnProfile() throws Exception {
        mockMvc.perform(get("/api/students/me").header("Authorization", bearer(login("student", STUDENT_PASSWORD))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("student"))
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    void studentCannotAccessAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/students").header("Authorization", bearer(login("student", STUDENT_PASSWORD))))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessProfileAndAdminEndpoint() throws Exception {
        String token = bearer(login("admin", ADMIN_PASSWORD));
        mockMvc.perform(get("/api/students/me").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"));
        mockMvc.perform(get("/api/admin/students").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    private String login(String username, String password) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(username, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresInSeconds").value(900))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("accessToken").asText();
    }

    private String json(String username, String password) throws Exception {
        return objectMapper.writeValueAsString(java.util.Map.of("username", username, "password", password));
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private static SecretKey testKey(String base64) {
        return Keys.hmacShaKeyFor(io.jsonwebtoken.io.Decoders.BASE64.decode(base64));
    }

    private static String token(String username, String role, SecretKey key, Instant expiration) {
        Instant issuedAt = Instant.now().minusSeconds(120);
        return Jwts.builder().subject(username).claim("roles", java.util.List.of(role))
                .issuedAt(Date.from(issuedAt)).expiration(Date.from(expiration))
                .signWith(key, Jwts.SIG.HS256).compact();
    }
}
