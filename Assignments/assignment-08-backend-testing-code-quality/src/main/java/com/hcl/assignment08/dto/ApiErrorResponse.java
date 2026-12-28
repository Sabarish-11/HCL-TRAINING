package com.hcl.assignment08.dto;

public record ApiErrorResponse(int status, String error, String message, String path) {
}
