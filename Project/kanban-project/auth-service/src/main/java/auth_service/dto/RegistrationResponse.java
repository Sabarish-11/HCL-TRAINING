package auth_service.dto;

public record RegistrationResponse(Long id, String username, String email, String role, boolean active) {}
