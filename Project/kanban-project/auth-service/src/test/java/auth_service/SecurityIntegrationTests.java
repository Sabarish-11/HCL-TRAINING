package auth_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import auth_service.repository.AppUserRepository;
import auth_service.entity.AppUser;
import auth_service.role.RoleName;
import auth_service.security.JwtService;
import auth_service.repository.RefreshTokenSessionRepository;
import auth_service.entity.RefreshTokenSession;
import auth_service.service.RefreshTokenService;
import java.time.Instant;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import io.jsonwebtoken.Claims;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private AppUserRepository appUserRepository;
    @Autowired private JwtService jwtService;
    @Autowired private RefreshTokenService refreshTokenService;
    @Autowired private RefreshTokenSessionRepository refreshTokenSessionRepository;

    @Test
    void bcryptEncodesAndVerifiesPassword() {
        String encoded = passwordEncoder.encode("SecurePassword123!");
        assertTrue(encoded.startsWith("$2"));
        assertTrue(passwordEncoder.matches("SecurePassword123!", encoded));
        assertTrue(!passwordEncoder.matches("wrong-password", encoded));
    }

    @Test
    void registrationAndSuccessfulLoginReturnJwt() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"day37user\",\"email\":\"day37@example.com\",\"password\":\"SecurePassword123!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"day37user\",\"password\":\"SecurePassword123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.refreshToken").isString())
                .andExpect(jsonPath("$.expiresInSeconds").value(300))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void unsuccessfulLoginReturnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"missing\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void duplicateRegistrationAndValidationReturnJsonErrors() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"duplicate\",\"email\":\"duplicate@example.com\",\"password\":\"SecurePassword123!\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"duplicate\",\"email\":\"duplicate@example.com\",\"password\":\"SecurePassword123!\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"x\",\"email\":\"not-an-email\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    void refreshRotatesLogoutRevokesAndPasswordIsNotReturned() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"rotation-user\",\"email\":\"rotation@example.com\",\"password\":\"SecurePassword123!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist());

        String login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"rotation-user\",\"password\":\"SecurePassword123!\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode loginJson = objectMapper.readTree(login);
        String access = loginJson.path("accessToken").asText();
        String refresh = loginJson.path("refreshToken").asText();

        assertTrue(jwtService.expirySeconds() == 300);

        String rotated = mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refreshToken").isString())
                .andExpect(jsonPath("$.expiresInSeconds").value(300))
                .andReturn().getResponse().getContentAsString();
        JsonNode rotatedJson = objectMapper.readTree(rotated);
        String rotatedAccess = rotatedJson.path("accessToken").asText();
        String rotatedRefresh = rotatedJson.path("refreshToken").asText();

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + rotatedAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + rotatedRefresh + "\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + rotatedRefresh + "\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + rotatedAccess))
                .andExpect(status().isUnauthorized());

        Claims claims = jwtService.parseAndValidate(rotatedAccess);
        mockMvc.perform(get("/api/auth/internal/access-tokens/{jti}/revoked", claims.getId())
                        .header("X-Internal-Revocation-Key",
                                "test-only-internal-revocation-key-32bytes-long"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revoked").value(true));
    }

    @Test
    void invalidAndExpiredRefreshTokensAreRejected() throws Exception {
        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"invalid.refresh.value\"}"))
                .andExpect(status().isUnauthorized());

        String expiredRaw = "expired-refresh-token-test";
        refreshTokenSessionRepository.save(new RefreshTokenSession(
                "missing-user", refreshTokenService.hash(expiredRaw),
                Instant.now().minusSeconds(1)));

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + expiredRaw + "\"}"))
                .andExpect(status().isGone());
    }

    @Test
    void adminRoleIsPreservedAndPublicRegistrationCannotCreateAdmin() throws Exception {
        AppUser admin = new AppUser();
        admin.setUsername("admin-user");
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("SecurePassword123!"));
        admin.setRole(RoleName.ADMIN);
        admin.setActive(true);
        appUserRepository.save(admin);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin-user\",\"password\":\"SecurePassword123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"public-admin\",\"email\":\"public@example.com\",\"password\":\"SecurePassword123!\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"));
    }
}
