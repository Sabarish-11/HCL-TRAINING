package auth_service.service;

import auth_service.dto.AppUserDto;
import auth_service.dto.LoginRequest;
import auth_service.dto.RegisterRequest;
import auth_service.dto.TokenResponse;
import auth_service.entity.AppUser;
import auth_service.entity.UserStatus;
import auth_service.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserService appUserService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_shouldDelegateToAppUserServiceAndReturnUserDto() {
        RegisterRequest request = new RegisterRequest(
                "sabarish",
                "sabarish@example.com",
                "password123"
        );

        AppUser registeredUser = new AppUser();
        registeredUser.setId(1L);
        registeredUser.setUsername("sabarish");
        registeredUser.setEmail("sabarish@example.com");
        registeredUser.setPassword("hashedPassword");

        when(appUserService.registerUser(any(AppUser.class)))
                .thenReturn(registeredUser);

        AppUserDto result = authService.register(request);

        assertEquals(1L, result.id());
        assertEquals("sabarish", result.username());
        assertEquals("sabarish@example.com", result.email());
        assertEquals(UserStatus.PENDING, result.status());

        verify(appUserService).registerUser(argThat(user ->
                user.getUsername().equals("sabarish")
                        && user.getEmail().equals("sabarish@example.com")
                        && user.getPassword().equals("password123")
        ));
    }

    @Test
    void login_shouldAuthenticateAndReturnTokenResponse() {
        LoginRequest request = new LoginRequest(
                "sabarish",
                "password123"
        );

        AppUser user = new AppUser();
        user.setId(1L);
        user.setUsername("sabarish");
        user.setEmail("sabarish@example.com");
        user.setPassword("hashedPassword");
        user.setActive(true);

        when(userRepository.findByUsername("sabarish"))
                .thenReturn(Optional.of(user));
        when(jwtService.generateToken("sabarish"))
                .thenReturn("test.jwt.token");
        when(jwtService.getExpirationSeconds())
                .thenReturn(1800L);

        TokenResponse response = authService.login(request);

        assertEquals("test.jwt.token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(1800L, response.expiresIn());
        assertEquals("sabarish", response.user().username());
        assertEquals(UserStatus.ACTIVE, response.user().status());

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));
        verify(jwtService).generateToken("sabarish");
    }

    @Test
    void login_shouldNotGenerateTokenWhenAuthenticationFails() {
        LoginRequest request = new LoginRequest(
                "sabarish",
                "wrongPassword"
        );

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenThrow(new AuthenticationException("Invalid credentials") {
        });

        assertThrows(
                AuthenticationException.class,
                () -> authService.login(request)
        );

        verify(userRepository, never()).findByUsername(anyString());
        verify(jwtService, never()).generateToken(anyString());
    }
}
