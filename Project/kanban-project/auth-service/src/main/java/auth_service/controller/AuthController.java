package auth_service.controller;

import auth_service.dto.AuthResponse;
import auth_service.dto.LoginRequest;
import auth_service.dto.RegisterRequest;
import auth_service.dto.RegistrationResponse;
import auth_service.entity.AppUser;
import auth_service.security.JwtService;
import auth_service.service.AppUserService;
import auth_service.service.DatabaseUserDetailsService;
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

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AppUserService appUserService;
    private final AuthenticationManager authenticationManager;
    private final DatabaseUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthController(AppUserService appUserService,
                          AuthenticationManager authenticationManager,
                          DatabaseUserDetailsService userDetailsService,
                          JwtService jwtService) {
        this.appUserService = appUserService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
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
        return new AuthResponse(jwtService.generateToken(user), "Bearer",
                user.getUsername(), role.replace("ROLE_", ""), jwtService.expirySeconds());
    }

    @GetMapping("/me")
    public AuthResponse me(Authentication authentication) {
        UserDetails user = userDetailsService.loadUserByUsername(authentication.getName());
        String role = user.getAuthorities().stream().findFirst().orElseThrow().getAuthority();
        return new AuthResponse(null, "Bearer", user.getUsername(), role.replace("ROLE_", ""), jwtService.expirySeconds());
    }
}
