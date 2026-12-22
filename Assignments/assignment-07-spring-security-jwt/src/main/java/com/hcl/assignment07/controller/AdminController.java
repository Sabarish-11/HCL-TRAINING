package com.hcl.assignment07.controller;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/students")
    public List<Map<String, Object>> students() {
        return List.of(
                Map.of("id", 1, "name", "Asha Example", "course", "Java"),
                Map.of("id", 2, "name", "Ravi Example", "course", "Spring Boot"));
    }
}
