package com.hcl.day25.notification;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component("emailNotificationSender")
@Primary
public class EmailNotificationSender implements NotificationSender {

    public EmailNotificationSender() {
        System.out.println("EmailNotificationSender constructor called.");
    }

    @PostConstruct
    public void initialize() {
        System.out.println("EmailNotificationSender initialized.");
    }

    @Override
    public void sendNotification(String recipient, String message) {
        System.out.println("EMAIL notification sent to: " + recipient);
        System.out.println("Message: " + message);
    }

    @PreDestroy
    public void cleanup() {
        System.out.println("EmailNotificationSender destroyed.");
    }
}