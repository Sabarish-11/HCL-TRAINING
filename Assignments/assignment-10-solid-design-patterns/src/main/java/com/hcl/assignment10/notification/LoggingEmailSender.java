package com.hcl.assignment10.notification;

import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Primary;

@Component
@Primary
public class LoggingEmailSender implements EmailSender {
    @Override
    public void sendRegistrationEmail(String recipient, String message) {
        // Intentionally no external email service: deterministic for the training project.
        System.out.println("Registration email queued for " + recipient);
    }
}
