package com.hcl.day25.service;

import java.util.List;

import com.hcl.day25.notification.NotificationSender;
import com.hcl.day25.repository.NotificationHistoryRepository;
import com.hcl.day25.support.NotificationFormatter;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationSender defaultSender;
    private final NotificationSender smsSender;
    private final NotificationFormatter formatter;
    private final NotificationHistoryRepository repository;

    // Constructor injection for all four dependencies
    public NotificationService(
            NotificationSender defaultSender,

            @Qualifier("smsNotificationSender")
            NotificationSender smsSender,

            NotificationFormatter formatter,

            NotificationHistoryRepository repository) {

        this.defaultSender = defaultSender;
        this.smsSender = smsSender;
        this.formatter = formatter;
        this.repository = repository;

        System.out.println("NotificationService constructor called.");
    }

    // Uses @Primary Email implementation
    public void sendDefaultNotification(
            String recipient, String message) {

        String formattedMessage =
                formatter.format(recipient, message);

        defaultSender.sendNotification(
                recipient, formattedMessage
        );

        repository.save(formattedMessage);
    }

    // Uses @Qualifier SMS implementation
    public void sendSmsNotification(
            String recipient, String message) {

        String formattedMessage =
                formatter.format(recipient, message);

        smsSender.sendNotification(
                recipient, formattedMessage
        );

        repository.save(formattedMessage);
    }

    public List<String> getNotificationHistory() {
        return repository.findAll();
    }
}