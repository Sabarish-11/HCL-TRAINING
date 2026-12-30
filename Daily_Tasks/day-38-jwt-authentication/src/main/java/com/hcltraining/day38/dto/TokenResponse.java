package com.hcltraining.day38.dto;

public record TokenResponse(String accessToken, String refreshToken, String tokenType,
                            String username, String role, long expiresInSeconds) {}
