
package auth_service.service;

import auth_service.dto.AppUserDto;
import auth_service.dto.LoginRequest;
import auth_service.dto.RegisterRequest;
import auth_service.dto.TokenResponse;
import auth_service.entity.AppUser;
import auth_service.repository.AppUserRepository;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AppUserService appUserService;
    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;
    private final JwtService jwtService;

    public AuthService(
            AppUserService appUserService,
            AuthenticationManager authenticationManager,
            AppUserRepository userRepository,
            JwtService jwtService) {

        this.appUserService = appUserService;
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    public AppUserDto register(RegisterRequest request) {

        AppUser user = new AppUser();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(request.password());

        AppUser registeredUser = appUserService.registerUser(user);

        return AppUserDto.from(registeredUser);
    }

    public TokenResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        AppUser user = userRepository.findByUsername(request.username())
                .orElseThrow(() ->
                        new IllegalStateException("Authenticated user not found")
                );

        String accessToken = jwtService.generateToken(user.getUsername());

        return new TokenResponse(
                accessToken,
                "Bearer",
                jwtService.getExpirationSeconds(),
                AppUserDto.from(user)
        );
    }
}
