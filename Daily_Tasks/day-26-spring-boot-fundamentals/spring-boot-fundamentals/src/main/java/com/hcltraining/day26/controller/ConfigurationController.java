package com.hcltraining.day26.controller;

import com.hcltraining.day26.properties.AppProperties;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/config")
public class ConfigurationController {

    private final AppProperties appProperties;
    private final Environment environment;

    public ConfigurationController(
            AppProperties appProperties,
            Environment environment) {
        this.appProperties = appProperties;
        this.environment = environment;
    }

    @GetMapping
    public Map<String, Object> getConfiguration() {
        return Map.of(
                "name", appProperties.getName(),
                "welcomeMessage", appProperties.getWelcomeMessage(),
                "maximumItems", appProperties.getMaximumItems(),
                "activeProfiles", environment.getActiveProfiles()
        );
    }
}