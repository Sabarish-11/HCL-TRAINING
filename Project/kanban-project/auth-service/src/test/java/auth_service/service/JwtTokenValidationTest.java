
package auth_service.service;

import java.time.Instant;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jwt.JwsHeader;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtTokenValidationTest {

    private SecretKey createTestKey(int start) {
        byte[] keyBytes = new byte[32];

        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) (start + i);
        }

        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    private JwtDecoder createDecoder(SecretKey secretKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer("auth-service")
        );

        return decoder;
    }

    private String createToken(SecretKey secretKey, String issuer) {
        JwtEncoder encoder = NimbusJwtEncoder.withSecretKey(secretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject("tester")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(1800))
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(),
                        claims
                )
        ).getTokenValue();
    }

    @Test
    void decoder_shouldRejectTokenSignedWithDifferentKey() {

        SecretKey signingKey = createTestKey(1);
        SecretKey differentKey = createTestKey(2);

        String token = createToken(signingKey, "auth-service");

        JwtDecoder decoder = createDecoder(differentKey);

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @Test
    void decoder_shouldRejectExpiredToken() {

        SecretKey secretKey = createTestKey(1);

        JwtEncoder encoder = NimbusJwtEncoder.withSecretKey(secretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();

        JwtDecoder decoder = createDecoder(secretKey);

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("auth-service")
                .subject("tester")
                .issuedAt(now.minusSeconds(120))
                .expiresAt(now.minusSeconds(60))
                .build();

        String token = encoder.encode(
                JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(),
                        claims
                )
        ).getTokenValue();

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @Test
    void decoder_shouldAcceptTokenWithCorrectIssuer() {

        SecretKey secretKey = createTestKey(1);

        String token = createToken(secretKey, "auth-service");

        JwtDecoder decoder = createDecoder(secretKey);

        assertDoesNotThrow(() -> decoder.decode(token));
    }

    @Test
    void decoder_shouldRejectTokenWithUnexpectedIssuer() {

        SecretKey secretKey = createTestKey(1);

        String token = createToken(secretKey, "unexpected-service");

        JwtDecoder decoder = createDecoder(secretKey);

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }
}
