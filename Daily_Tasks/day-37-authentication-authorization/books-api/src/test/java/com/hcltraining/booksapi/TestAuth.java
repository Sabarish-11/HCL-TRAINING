package com.hcltraining.booksapi;

import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

final class TestAuth {
    private TestAuth() {
    }

    static RequestPostProcessor user() {
        return httpBasic("test-user", "user-password");
    }

    static RequestPostProcessor admin() {
        return httpBasic("test-admin", "admin-password");
    }
}
