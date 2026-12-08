package auth_service.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private SecretKey createTestKey() {
        byte[] keyBytes = new byte[32];

        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) (i + 1);
        }

        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    @Test
    void generateToken_shouldContainExpectedClaims() {
        SecretKey secretKey = createTestKey();

        JwtEncoder encoder = NimbusJwtEncoder.withSecretKey(secretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();

        JwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        JwtService jwtService = new JwtService(encoder, 1800);

        String token = jwtService.generateToken("sabarish");

        Jwt decodedToken = decoder.decode(token);

        assertEquals("sabarish", decodedToken.getSubject());
        assertEquals("auth-service", decodedToken.getClaimAsString("iss"));
        assertNotNull(decodedToken.getIssuedAt());
        assertNotNull(decodedToken.getExpiresAt());
        assertEquals(1800, jwtService.getExpirationSeconds());
    }

    @Test
    void constructor_shouldRejectZeroExpiration() {
        SecretKey secretKey = createTestKey();

        JwtEncoder encoder = NimbusJwtEncoder.withSecretKey(secretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();

        assertThrows(
                IllegalArgumentException.class,
                () -> new JwtService(encoder, 0)
        );
    }

    @Test
    void constructor_shouldRejectNegativeExpiration() {
        SecretKey secretKey = createTestKey();

        JwtEncoder encoder = NimbusJwtEncoder.withSecretKey(secretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();

        assertThrows(
                IllegalArgumentException.class,
                () -> new JwtService(encoder, -1)
        );
    }
}
