package com.hcltraining.task.security;

public interface AccessRevocationLookup {
    boolean isRevoked(String jti);
}
