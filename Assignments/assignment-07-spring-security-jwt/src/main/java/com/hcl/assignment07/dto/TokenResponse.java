package com.hcl.assignment07.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
}
