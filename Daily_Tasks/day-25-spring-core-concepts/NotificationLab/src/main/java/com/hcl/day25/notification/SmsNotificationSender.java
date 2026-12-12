package com.hcl.day25.notification;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.springframework.stereotype.Component;

@Component("smsNotificationSender")
public class SmsNotificationSender implements NotificationSender {

    public SmsNotificationSender() {
        System.out.println("SmsNotificationSender constructor called.");
    }

    @PostConstruct
    public void initialize() {
        System.out.println("SmsNotificationSender initialized.");
    }

    @Override
    public void sendNotification(String recipient, String message) {
        System.out.println("SMS notification sent to: " + recipient);
        System.out.println("Message: " + message);
    }

    @PreDestroy
    public void cleanup() {
        System.out.println("SmsNotificationSender destroyed.");
    }
}