package com.hcltraining.day38.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="revoked_access_token")
public class RevokedAccessToken {
    @Id
    @Column(length=64)
    private String jti;
    @Column(nullable=false)
    private Instant expiresAt;

    protected RevokedAccessToken(){}
    public RevokedAccessToken(String jti, Instant expiresAt){this.jti=jti;this.expiresAt=expiresAt;}
    public String getJti(){return jti;}
    public Instant getExpiresAt(){return expiresAt;}
}
