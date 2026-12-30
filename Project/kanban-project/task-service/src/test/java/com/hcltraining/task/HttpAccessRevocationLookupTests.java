package com.hcltraining.task;

import com.hcltraining.task.security.HttpAccessRevocationLookup;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpAccessRevocationLookupTests {
    @Test
    void missingUrlAndMissingKeyFailClosed() {
        ObjectMapper objectMapper = new ObjectMapper();

        assertTrue(new HttpAccessRevocationLookup(
                "", "test-only-internal-revocation-key-32bytes-long",
                objectMapper).isRevoked("test-jti"));

        assertTrue(new HttpAccessRevocationLookup(
                "http://127.0.0.1:1", "",
                objectMapper).isRevoked("test-jti"));
    }

    @Test
    void unavailableAuthServiceFailsClosed() {
        assertTrue(new HttpAccessRevocationLookup(
                "http://127.0.0.1:1",
                "test-only-internal-revocation-key-32bytes-long",
                new ObjectMapper()).isRevoked("test-jti"));
    }
}
