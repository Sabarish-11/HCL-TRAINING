package com.hcltraining.day38.controller;

import com.hcltraining.day38.dto.LoginRequest;
import com.hcltraining.day38.dto.TokenRequest;
import com.hcltraining.day38.dto.TokenResponse;
import com.hcltraining.day38.service.AuthService;
import com.hcltraining.day38.repository.RevokedAccessTokenRepository;
import com.hcltraining.day38.model.RevokedAccessToken;
import com.hcltraining.day38.security.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService auth;
    private final JwtService jwtService;
    private final RevokedAccessTokenRepository revokedTokens;
    public AuthController(AuthService auth, JwtService jwtService,
                          RevokedAccessTokenRepository revokedTokens){
        this.auth=auth;this.jwtService=jwtService;this.revokedTokens=revokedTokens;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request){
        return auth.login(request.username(),request.password());
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody TokenRequest request){
        return auth.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody TokenRequest request,
                                       @RequestHeader(value="Authorization",required=false) String authorization){
        auth.logout(request.refreshToken());
        if(authorization != null && authorization.startsWith("Bearer ")) {
            try {
                Claims claims=jwtService.parseAndValidate(authorization.substring(7));
                revokedTokens.save(new RevokedAccessToken(claims.getId(),claims.getExpiration().toInstant()));
            } catch(Exception ignored){}
        }
        return ResponseEntity.noContent().build();
    }
}
