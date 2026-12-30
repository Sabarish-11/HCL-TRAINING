package com.hcl.assignment10.notification;

public interface EmailSender {
    void sendRegistrationEmail(String recipient, String message);
}
