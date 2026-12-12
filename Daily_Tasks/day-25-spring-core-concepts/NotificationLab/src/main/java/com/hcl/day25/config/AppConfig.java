package com.hcl.day25.config;

import com.hcl.day25.support.NotificationFormatter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.hcl.day25")
public class AppConfig {

    @Bean
    public NotificationFormatter notificationFormatter() {
        System.out.println("Creating NotificationFormatter bean.");

        return new NotificationFormatter();
    }
}