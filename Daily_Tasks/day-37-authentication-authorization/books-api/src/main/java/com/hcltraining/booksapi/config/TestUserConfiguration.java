package com.hcltraining.booksapi.config;

import com.hcltraining.booksapi.entity.AppRole;
import com.hcltraining.booksapi.entity.AppUser;
import com.hcltraining.booksapi.repository.AppUserRepository;
import java.util.Set;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("test")
public class TestUserConfiguration {

    @Bean
    ApplicationRunner seedTestUsers(AppUserRepository users,
                                    PasswordEncoder passwordEncoder) {
        return arguments -> {
            if (users.findByUsername("test-user").isEmpty()) {
                users.save(new AppUser("test-user", "test-user@example.test",
                        passwordEncoder.encode("user-password"), true,
                        Set.of(AppRole.USER)));
            }
            if (users.findByUsername("test-admin").isEmpty()) {
                users.save(new AppUser("test-admin", "test-admin@example.test",
                        passwordEncoder.encode("admin-password"), true,
                        Set.of(AppRole.ADMIN)));
            }
        };
    }
}
