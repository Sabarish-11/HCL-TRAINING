package com.hcl.assignment10.adapter;

import com.hcl.assignment10.notification.EmailSender;
import org.springframework.stereotype.Component;

@Component
public class LegacyEmailSenderAdapter implements EmailSender {
    private final LegacyEmailClient legacyClient = new LegacyEmailClient();

    @Override
    public void sendRegistrationEmail(String recipient, String message) {
        legacyClient.queueForAddress(recipient, "Student registration", message);
    }
}
