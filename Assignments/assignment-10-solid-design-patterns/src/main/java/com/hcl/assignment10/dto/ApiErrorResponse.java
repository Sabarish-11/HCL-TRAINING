package com.hcl.assignment10.dto;

public record ApiErrorResponse(int status, String error, String message, String path) {
}
