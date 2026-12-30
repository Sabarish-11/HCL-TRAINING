package com.hcltraining.task.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class HttpAccessRevocationLookup implements AccessRevocationLookup {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .build();
    private final String authBaseUrl;
    private final String internalKey;
    private final ObjectMapper objectMapper;

    public HttpAccessRevocationLookup(
            @Value("${security.revocation.auth-base-url:http://localhost:8081}") String authBaseUrl,
            @Value("${security.revocation.internal-key:}") String internalKey,
            ObjectMapper objectMapper) {
        this.authBaseUrl = authBaseUrl.replaceAll("/+$", "");
        this.internalKey = internalKey;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean isRevoked(String jti) {
        if (jti == null || jti.isBlank() || authBaseUrl.isBlank()
                || internalKey == null || internalKey.length() < 32) {
            return true;
        }
        try {
            String encodedJti = URLEncoder.encode(jti, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(authBaseUrl + "/api/auth/internal/access-tokens/"
                            + encodedJti + "/revoked"))
                    .timeout(Duration.ofSeconds(2))
                    .header("X-Internal-Revocation-Key", internalKey)
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return true;
            }
            String body = response.body();
            if (body == null || body.isBlank()) {
                return true;
            }
            JsonNode root = objectMapper.readTree(body);
            if (!root.isObject()) {
                return true;
            }
            JsonNode revoked = root.get("revoked");
            if (revoked == null || !revoked.isBoolean()) {
                return true;
            }
            return revoked.booleanValue();
        } catch (Exception exception) {
            // Fail closed: revocation lookup failure is an authentication failure.
            return true;
        }
    }
}
