package com.hcltraining.day38;

import com.hcltraining.day38.model.AppUser;
import com.hcltraining.day38.repository.UserRepository;
import com.hcltraining.day38.security.JwtService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
class JwtAuthenticationTests {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired ObjectMapper mapper;
    @Autowired JwtService jwtService;

    @BeforeEach
    void seed(){ if(users.findByUsername("student").isEmpty()) users.save(new AppUser("student",encoder.encode("Password123!"),"USER")); }

    @Test void loginRefreshRotationLogoutAndReuse() throws Exception{
        String login=mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"student\",\"password\":\"Password123!\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.expiresInSeconds").value(300))
                .andExpect(jsonPath("$.password").doesNotExist()).andReturn().getResponse().getContentAsString();
        JsonNode first=mapper.readTree(login);
        String access=first.path("accessToken").asText();
        String refresh=first.path("refreshToken").asText();
        mvc.perform(get("/protected/profile").header("Authorization","Bearer "+access))
                .andExpect(status().isOk());

        String rotated=mvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\""+refresh+"\"}")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode second=mapper.readTree(rotated);
        mvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\""+refresh+"\"}")).andExpect(status().isUnauthorized());

        mvc.perform(post("/auth/logout").contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization","Bearer "+second.path("accessToken").asText())
                .content("{\"refreshToken\":\""+second.path("refreshToken").asText()+"\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/protected/profile")
                        .header("Authorization","Bearer "+second.path("accessToken").asText()))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\""+second.path("refreshToken").asText()+"\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test void unauthorizedTamperedAndInvalidRefreshRejected() throws Exception{
        mvc.perform(get("/protected/profile")).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"not-a-real-token\"}")).andExpect(status().isUnauthorized());

        String valid=jwtService.generateAccessToken("student","USER");
        String tampered=valid+".tampered";
        mvc.perform(get("/protected/profile").header("Authorization","Bearer "+tampered))
                .andExpect(status().isUnauthorized());
    }

    @Test void expiredAndMissingExpiryTokensRejected() throws Exception{
        String key="test-only-day38-secret-key-that-is-at-least-32-bytes";
        String expired=Jwts.builder().subject("student").claim("role","USER").claim("token_type","access")
                .id(UUID.randomUUID().toString()).expiration(Date.from(Instant.now().minusSeconds(30)))
                .signWith(Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8))).compact();
        mvc.perform(get("/protected/profile").header("Authorization","Bearer "+expired)).andExpect(status().isUnauthorized());

        String missing=Jwts.builder().subject("student").claim("role","USER").claim("token_type","access")
                .id(UUID.randomUUID().toString()).signWith(Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8))).compact();
        mvc.perform(get("/protected/profile").header("Authorization","Bearer "+missing)).andExpect(status().isUnauthorized());
    }

    @Test void loginFailureRejected() throws Exception {
        assertEquals(300,JwtService.ACCESS_EXPIRY_SECONDS);
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"student\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
    }
}
