package com.hcl.assignment07.controller;

import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @GetMapping("/me")
    public Map<String, String> currentProfile(Authentication authentication) {
        return Map.of("username", authentication.getName(), "role", authentication.getAuthorities()
                .stream().findFirst().orElseThrow().getAuthority().substring("ROLE_".length()));
    }
}
