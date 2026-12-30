package com.hcltraining.day38.service;

import com.hcltraining.day38.dto.TokenResponse;
import com.hcltraining.day38.model.AppUser;
import com.hcltraining.day38.model.RefreshSession;
import com.hcltraining.day38.repository.RefreshSessionRepository;
import com.hcltraining.day38.repository.UserRepository;
import com.hcltraining.day38.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthService {
    private final UserRepository users;
    private final RefreshSessionRepository sessions;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final SecureRandom random=new SecureRandom();

    public AuthService(UserRepository users, RefreshSessionRepository sessions,
                       PasswordEncoder encoder, JwtService jwt){
        this.users=users;this.sessions=sessions;this.encoder=encoder;this.jwt=jwt;
    }

    @Transactional
    public AppUser register(String username,String password,String role){
        if(users.findByUsername(username).isPresent()) throw new IllegalArgumentException("Duplicate username");
        return users.save(new AppUser(username,encoder.encode(password),
                "ADMIN".equalsIgnoreCase(role)?"USER":"USER"));
    }

    @Transactional
    public TokenResponse login(String username,String password){
        AppUser user=users.findByUsername(username).orElseThrow(()->new IllegalArgumentException("Invalid credentials"));
        if(!encoder.matches(password,user.getPassword())) throw new IllegalArgumentException("Invalid credentials");
        String refresh=issue(username);
        return new TokenResponse(jwt.generateAccessToken(username,user.getRole()),refresh,"Bearer",username,user.getRole(),300);
    }

    @Transactional
    public TokenResponse refresh(String raw){
        RefreshSession session=sessions.findByTokenHash(hash(raw))
                .orElseThrow(()->new IllegalArgumentException("Invalid refresh token"));
        if(session.isRevoked()) throw new IllegalArgumentException("Refresh token reused or revoked");
        if(session.getExpiresAt().isBefore(Instant.now())) throw new IllegalArgumentException("Refresh token expired");
        session.revoke();
        String replacement=issue(session.getUsername());
        AppUser user=users.findByUsername(session.getUsername()).orElseThrow();
        return new TokenResponse(jwt.generateAccessToken(user.getUsername(),user.getRole()),
                replacement,"Bearer",user.getUsername(),user.getRole(),300);
    }

    @Transactional
    public void logout(String raw){
        sessions.findByTokenHash(hash(raw)).ifPresent(RefreshSession::revoke);
    }

    private String issue(String username){
        byte[] bytes=new byte[32]; random.nextBytes(bytes);
        String raw=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.save(new RefreshSession(username,hash(raw),Instant.now().plusSeconds(86400)));
        return raw;
    }

    public String hash(String raw){
        try{
            byte[] bytes=MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder out=new StringBuilder();
            for(byte b:bytes) out.append(String.format("%02x",b));
            return out.toString();
        }catch(Exception e){throw new IllegalStateException(e);}
    }
}
