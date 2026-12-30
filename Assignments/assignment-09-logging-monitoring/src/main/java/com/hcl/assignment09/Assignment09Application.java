package com.hcl.assignment09;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Assignment09Application {

    private static final Logger LOG = LoggerFactory.getLogger(Assignment09Application.class);

    public static void main(String[] args) {
        SpringApplication.run(Assignment09Application.class, args);
    }

    @Bean
    ApplicationRunner startupLogger() {
        return args -> LOG.info("Application started successfully");
    }
}
