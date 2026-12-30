package com.hcltraining.booksapi;

import com.hcltraining.booksapi.dto.BookRequest;
import com.hcltraining.booksapi.entity.AppRole;
import com.hcltraining.booksapi.repository.AppUserRepository;
import com.hcltraining.booksapi.service.BookService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationAuthorizationTests {

    private static final String VALID_BOOK =
            "{\"title\":\"Secure book\",\"author\":\"Secure author\","
                    + "\"isbn\":\"9780134685991\",\"price\":25.00}";

    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AppUserRepository appUserRepository;
    @Autowired private UserDetailsService userDetailsService;
    @Autowired private BookService bookService;
    @Autowired private MockMvc mockMvc;

    @Test
    void bcryptHashesAndMatchesPasswordsWithoutPersistingPlaintext() {
        String encoded = passwordEncoder.encode("some-password");

        assertThat(encoded).startsWith("$2");
        assertThat(encoded).isNotEqualTo("some-password");
        assertThat(passwordEncoder.matches("some-password", encoded)).isTrue();
        assertThat(passwordEncoder.matches("wrong-password", encoded)).isFalse();
        assertThat(appUserRepository.findByUsername("test-user").orElseThrow()
                .getPasswordHash()).isNotEqualTo("user-password");
    }

    @Test
    void userDetailsServiceLoadsDatabaseRolesAndRejectsUnknownNames() {
        var user = userDetailsService.loadUserByUsername("test-user");
        var admin = userDetailsService.loadUserByUsername("test-admin");

        assertThat(user.getAuthorities()).extracting("authority")
                .containsExactly("ROLE_USER");
        assertThat(admin.getAuthorities()).extracting("authority")
                .containsExactly("ROLE_ADMIN");
        assertThat(appUserRepository.findByUsername("test-user").orElseThrow()
                .getRoles()).containsExactly(AppRole.USER);
        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("missing-user"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void unauthenticatedAndForbiddenResponsesAreStableJson() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.detail").value(
                        "Authentication is required to access this resource."))
                .andExpect(jsonPath("$.trace").doesNotExist());

        mockMvc.perform(post("/api/books").with(TestAuth.user())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BOOK))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"))
                .andExpect(jsonPath("$.detail").value(
                        "You do not have permission to access this resource."))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void userCanListViewAndBorrowBooks() throws Exception {
        long id = createBook();

        mockMvc.perform(get("/api/books").with(TestAuth.user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").exists());
        mockMvc.perform(get("/api/books/{id}", id).with(TestAuth.user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
        mockMvc.perform(post("/api/books/{id}/borrow", id).with(TestAuth.user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(4));
    }

    @Test
    void userCannotCreateReplacePatchOrDeleteBooks() throws Exception {
        long id = createBook();

        mockMvc.perform(post("/api/books").with(TestAuth.user())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BOOK))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/books/{id}", id).with(TestAuth.user())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BOOK))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/books/{id}", id).with(TestAuth.user())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Not allowed\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/books/{id}", id).with(TestAuth.user()))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateReplacePatchAndDeleteBooks() throws Exception {
        String suffix = UUID.randomUUID().toString();
        String book = "{\"title\":\"Admin book " + suffix
                + "\",\"author\":\"Admin author " + suffix
                + "\",\"isbn\":\"9780134685991\",\"price\":25.00}";
        String response = mockMvc.perform(post("/api/books").with(TestAuth.admin())
                        .contentType(MediaType.APPLICATION_JSON).content(book))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = Long.parseLong(response.replaceAll(
                "(?s).*\\\"id\\\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(put("/api/books/{id}", id).with(TestAuth.admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Replacement " + suffix
                                + "\",\"author\":\"Admin author " + suffix
                                + "\",\"isbn\":\"9780134685991\",\"price\":26.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Replacement " + suffix));
        mockMvc.perform(patch("/api/books/{id}", id).with(TestAuth.admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\":27.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(27.0));
        mockMvc.perform(delete("/api/books/{id}", id).with(TestAuth.admin()))
                .andExpect(status().isNoContent());
    }

    @Test
    void authorEndpointsRequireAuthenticationAndOpenApiRemainsPublic()
            throws Exception {
        mockMvc.perform(get("/api/authors"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/authors/1/books"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/authors").with(TestAuth.user()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void corsAllowsConfiguredLocalOriginButRejectsUnknownOrigins() throws Exception {
        mockMvc.perform(options("/api/books")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().string("Access-Control-Allow-Origin",
                                "http://localhost:3000"));

        mockMvc.perform(options("/api/books")
                        .header("Origin", "https://untrusted.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().doesNotExist("Access-Control-Allow-Origin"));
    }

    private long createBook() {
        String suffix = UUID.randomUUID().toString();
        return bookService.create(new BookRequest("Auth " + suffix,
                "Auth Author " + suffix, "9780134685991", 18.00)).id();
    }
}
