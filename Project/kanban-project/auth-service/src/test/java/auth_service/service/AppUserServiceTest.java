
package auth_service.service;

import auth_service.entity.AppUser;
import auth_service.entity.UserStatus;
import auth_service.exception.DuplicateUserException;
import auth_service.exception.InvalidUserStateException;
import auth_service.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppUserServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AppUserService userService;

    @Test
    void registerUser_shouldHashPasswordAndSavePendingUser() {
        AppUser newUser = new AppUser();
        newUser.setUsername("sabarish");
        newUser.setEmail("sabarish@example.com");
        newUser.setPassword("rawPassword123");

        when(userRepository.findByUsername("sabarish"))
                .thenReturn(Optional.empty());

        when(userRepository.findByEmail("sabarish@example.com"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("rawPassword123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AppUser savedUser = userService.registerUser(newUser);

        assertEquals("hashedPassword", savedUser.getPassword());
        assertNotEquals("rawPassword123", savedUser.getPassword());
        assertEquals(UserStatus.PENDING, savedUser.getStatus());
        assertFalse(savedUser.isActive());

        verify(passwordEncoder).encode("rawPassword123");
        verify(userRepository).save(newUser);
    }

    @Test
    void registerUser_shouldRejectDuplicateUsername() {
        AppUser existingUser = new AppUser();
        existingUser.setUsername("sabarish");

        when(userRepository.findByUsername("sabarish"))
                .thenReturn(Optional.of(existingUser));

        AppUser newUser = new AppUser();
        newUser.setUsername("sabarish");
        newUser.setEmail("sabarish@example.com");
        newUser.setPassword("rawPassword123");

        assertThrows(
                DuplicateUserException.class,
                () -> userService.registerUser(newUser)
        );

        verify(userRepository, never()).findByEmail(anyString());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(AppUser.class));
    }

    @Test
    void registerUser_shouldRejectDuplicateEmail() {
        AppUser existingUser = new AppUser();
        existingUser.setEmail("sabarish@example.com");

        when(userRepository.findByUsername("newuser"))
                .thenReturn(Optional.empty());

        when(userRepository.findByEmail("sabarish@example.com"))
                .thenReturn(Optional.of(existingUser));

        AppUser newUser = new AppUser();
        newUser.setUsername("newuser");
        newUser.setEmail("sabarish@example.com");
        newUser.setPassword("rawPassword123");

        assertThrows(
                DuplicateUserException.class,
                () -> userService.registerUser(newUser)
        );

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(AppUser.class));
    }

    @Test
    void activateUser_shouldRejectAlreadyActiveUser() {
        AppUser existingUser = new AppUser();
        existingUser.setUsername("sabarish");
        existingUser.setActive(true);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(existingUser));

        assertThrows(
                InvalidUserStateException.class,
                () -> userService.activateUser(1L)
        );

        verify(userRepository, never()).save(any(AppUser.class));
    }

    @Test
    void activateUser_shouldRejectUnknownUser() {
        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidUserStateException.class,
                () -> userService.activateUser(99L)
        );

        verify(userRepository, never()).save(any(AppUser.class));
    }
}
