package auth_service.service;

import auth_service.entity.UserStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class UserNotificationServiceTest {

    private final UserNotificationService notificationService =
            new UserNotificationService();

    @Test
    void shouldCreatePendingNotification() {
        String message = notificationService.createNotification(
                "sabarish", UserStatus.PENDING);

        assertTrue(message.contains("Hello sabarish"));
        assertTrue(message.contains("waiting for activation"));
    }

    @Test
    void shouldCreateActiveNotification() {
        String message = notificationService.createNotification(
                "sabarish", UserStatus.ACTIVE);

        assertTrue(message.contains("Hello sabarish"));
        assertTrue(message.contains("account is now active"));
    }
}