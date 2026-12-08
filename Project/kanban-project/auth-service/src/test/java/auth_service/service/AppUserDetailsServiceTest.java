package auth_service.service;

import auth_service.entity.AppUser;
import auth_service.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppUserDetailsServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private AppUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername_shouldLoadActiveUser() {
        AppUser user = new AppUser();
        user.setUsername("sabarish");
        user.setPassword("hashedPassword");
        user.setActive(true);

        when(userRepository.findByUsername("sabarish"))
                .thenReturn(Optional.of(user));

        UserDetails userDetails =
                userDetailsService.loadUserByUsername("sabarish");

        assertEquals("sabarish", userDetails.getUsername());
        assertEquals("hashedPassword", userDetails.getPassword());
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_AUTHENTICATED")));
    }

    @Test
    void loadUserByUsername_shouldDisableInactiveUser() {
        AppUser user = new AppUser();
        user.setUsername("pendingUser");
        user.setPassword("hashedPassword");
        user.setActive(false);

        when(userRepository.findByUsername("pendingUser"))
                .thenReturn(Optional.of(user));

        UserDetails userDetails =
                userDetailsService.loadUserByUsername("pendingUser");

        assertFalse(userDetails.isEnabled());
    }

    @Test
    void loadUserByUsername_shouldRejectUnknownUser() {
        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("unknown")
        );
    }
}
