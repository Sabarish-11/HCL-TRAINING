package com.hcltraining.day38.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ProtectedController {
    @GetMapping("/protected/profile")
    public Map<String,Object> profile(Authentication authentication){
        return Map.of("username",authentication.getName(),"authorities",authentication.getAuthorities());
    }
}
