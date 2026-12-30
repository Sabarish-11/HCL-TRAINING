package auth_service.dto;

public record AuthResponse(String accessToken, String tokenType, String username, String role, long expiresInSeconds) {}
