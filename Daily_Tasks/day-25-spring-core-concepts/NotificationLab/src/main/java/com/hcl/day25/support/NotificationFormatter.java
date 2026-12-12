package com.hcl.day25.support;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NotificationFormatter {

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public String format(String recipient, String message) {
        return "[" + LocalDateTime.now().format(formatter) +
                "] To: " + recipient +
                " | Message: " + message;
    }
}