package auth_service.controller;

import auth_service.dto.AuthResponse;
import auth_service.dto.LoginRequest;
import auth_service.dto.LogoutRequest;
import auth_service.dto.RegisterRequest;
import auth_service.dto.RefreshRequest;
import auth_service.dto.RegistrationResponse;
import auth_service.dto.RevocationStatusResponse;
import auth_service.entity.RevokedAccessToken;
import auth_service.repository.RevokedAccessTokenRepository;
import auth_service.entity.AppUser;
import auth_service.security.JwtService;
import auth_service.service.AppUserService;
import auth_service.service.DatabaseUserDetailsService;
import auth_service.service.RefreshTokenService;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.beans.factory.annotation.Value;
import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AppUserService appUserService;
    private final AuthenticationManager authenticationManager;
    private final DatabaseUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final RevokedAccessTokenRepository revokedAccessTokenRepository;
    private final String revocationInternalKey;

    public AuthController(AppUserService appUserService,
                          AuthenticationManager authenticationManager,
                          DatabaseUserDetailsService userDetailsService,
                          JwtService jwtService,
                          RefreshTokenService refreshTokenService,
                          RevokedAccessTokenRepository revokedAccessTokenRepository,
                          @Value("${security.internal.revocation-key:}") String revocationInternalKey) {
        this.appUserService = appUserService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.revokedAccessTokenRepository = revokedAccessTokenRepository;
        this.revocationInternalKey = revocationInternalKey;
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody RegisterRequest request) {
        AppUser user = new AppUser();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(request.password());
        AppUser saved = appUserService.registerUser(user);
        RegistrationResponse response = new RegistrationResponse(
                saved.getId(), saved.getUsername(), saved.getEmail(),
                saved.getRole().name(), saved.isActive());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserDetails user = userDetailsService.loadUserByUsername(authentication.getName());
        String role = user.getAuthorities().stream().findFirst().orElseThrow().getAuthority();
        return new AuthResponse(jwtService.generateToken(user),
                refreshTokenService.issue(user.getUsername()), "Bearer",
                user.getUsername(), role.replace("ROLE_", ""), jwtService.expirySeconds());
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return refreshTokenService.rotate(request.refreshToken());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request,
                                       @RequestHeader(value = "Authorization", required = false) String authorization) {
        refreshTokenService.revoke(request.refreshToken());
        if (authorization != null && authorization.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.parseAndValidate(authorization.substring(7));
                if (claims.getId() != null && claims.getExpiration() != null) {
                    revokedAccessTokenRepository.save(new RevokedAccessToken(
                            claims.getId(), claims.getExpiration().toInstant()));
                }
            } catch (Exception ignored) {
                // Refresh-session revocation still succeeds for an invalid access token.
            }
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/internal/access-tokens/{jti}/revoked")
    public ResponseEntity<RevocationStatusResponse> accessTokenRevocationStatus(
            @PathVariable String jti,
            @RequestHeader(value = "X-Internal-Revocation-Key", required = false) String suppliedKey) {
        if (revocationInternalKey == null || revocationInternalKey.length() < 32
                || suppliedKey == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
        if (!java.security.MessageDigest.isEqual(
                revocationInternalKey.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                suppliedKey.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        boolean revoked = revokedAccessTokenRepository.findById(jti)
                .map(token -> token.getExpiresAt().isAfter(Instant.now()))
                .orElse(false);
        return ResponseEntity.ok(new RevocationStatusResponse(revoked));
    }

    @GetMapping("/me")
    public AuthResponse me(Authentication authentication) {
        UserDetails user = userDetailsService.loadUserByUsername(authentication.getName());
        String role = user.getAuthorities().stream().findFirst().orElseThrow().getAuthority();
        return new AuthResponse(null, null, "Bearer", user.getUsername(),
                role.replace("ROLE_", ""), jwtService.expirySeconds());
    }
}
