package auth_service.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        String username,
        String role,
        long expiresInSeconds
) {}
