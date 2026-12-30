package com.hcltraining.day38.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="refresh_session")
public class RefreshSession {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false) private String username;
    @Column(nullable=false, unique=true, length=64) private String tokenHash;
    @Column(nullable=false) private Instant expiresAt;
    @Column(nullable=false) private boolean revoked;

    protected RefreshSession(){}
    public RefreshSession(String username, String tokenHash, Instant expiresAt) {
        this.username=username; this.tokenHash=tokenHash; this.expiresAt=expiresAt;
    }
    public String getUsername(){return username;}
    public Instant getExpiresAt(){return expiresAt;}
    public boolean isRevoked(){return revoked;}
    public void revoke(){revoked=true;}
}
