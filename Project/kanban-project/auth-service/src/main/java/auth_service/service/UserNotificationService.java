package auth_service.service;

import auth_service.entity.UserStatus;
import org.springframework.stereotype.Service;

@Service
public class UserNotificationService {

    public String createNotification(String username, UserStatus status) {

        String message = switch (status) {
            case PENDING -> "Your account is waiting for activation.";
            case ACTIVE -> "Your account is now active. Welcome!";
        };

        return """
                Hello %s,

                %s

                Thank you,
                Kanban Team
                """.formatted(username, message);
    }
}