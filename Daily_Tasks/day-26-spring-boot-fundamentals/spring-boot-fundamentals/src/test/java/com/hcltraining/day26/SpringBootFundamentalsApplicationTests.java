package com.hcltraining.day26;

import com.hcltraining.day26.properties.AppProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("dev")
class SpringBootFundamentalsApplicationTests {

    @Autowired
    private AppProperties appProperties;

    @Autowired
    private Environment environment;

    @Test
    void contextLoads() {
    }

    @Test
    void loadsApplicationProperties() {
        assertEquals("spring-boot-fundamentals", appProperties.getName());
        assertEquals("Development environment", appProperties.getWelcomeMessage());
        assertEquals(10, appProperties.getMaximumItems());
    }

    @Test
    void activatesDevelopmentProfile() {
        assertTrue(environment.acceptsProfiles("dev"));
    }
}