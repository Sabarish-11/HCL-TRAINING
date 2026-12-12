package com.hcl.day25.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

@Repository
public class NotificationHistoryRepository {

    private final List<String> notificationHistory =
            new ArrayList<>();

    public NotificationHistoryRepository() {
        System.out.println(
            "NotificationHistoryRepository constructor called."
        );
    }

    public void save(String notificationDetails) {
        notificationHistory.add(notificationDetails);
        System.out.println("Notification history saved.");
    }

    public List<String> findAll() {
        return List.copyOf(notificationHistory);
    }
}