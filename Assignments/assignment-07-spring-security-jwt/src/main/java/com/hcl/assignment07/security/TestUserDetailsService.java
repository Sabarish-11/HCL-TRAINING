package com.hcl.assignment07.security;

import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class TestUserDetailsService implements UserDetailsService {
    private final List<UserDetails> users;

    public TestUserDetailsService(PasswordEncoder encoder) {
        users = List.of(
                User.withUsername("admin")
                        .password(encoder.encode("AdminTest!2026"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                        .build(),
                User.withUsername("student")
                        .password(encoder.encode("StudentTest!2026"))
                        .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))
                        .build());
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDetails storedUser = users.stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return User.withUsername(storedUser.getUsername())
                .password(storedUser.getPassword())
                .authorities(storedUser.getAuthorities())
                .accountExpired(!storedUser.isAccountNonExpired())
                .accountLocked(!storedUser.isAccountNonLocked())
                .credentialsExpired(!storedUser.isCredentialsNonExpired())
                .disabled(!storedUser.isEnabled())
                .build();
    }
}
