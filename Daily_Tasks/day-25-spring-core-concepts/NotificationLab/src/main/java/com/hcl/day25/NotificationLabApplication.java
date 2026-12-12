package com.hcl.day25;

import com.hcl.day25.config.AppConfig;
import com.hcl.day25.scope.ScopeDemo;
import com.hcl.day25.service.NotificationService;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class NotificationLabApplication {

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println("   NOTIFICATION LAB APPLICATION");
        System.out.println("==================================");

        // Start the Spring IoC container
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            System.out.println("\nSpring ApplicationContext started.");

            // Retrieve the service bean
            NotificationService notificationService =
                    context.getBean(NotificationService.class);

            // Demonstrate @Primary (Email)
            notificationService.sendDefaultNotification(
                    "sabarish@example.com",
                    "Welcome to Spring Framework!"
            );

            // Demonstrate @Qualifier (SMS)
            notificationService.sendSmsNotification(
                    "+919876543210",
                    "Your verification code is 123456."
            );

            // Display notification history
            System.out.println("\n========== NOTIFICATION HISTORY ==========");

            notificationService.getNotificationHistory()
                    .forEach(System.out::println);

            // Demonstrate Singleton and Prototype scopes
            ScopeDemo scopeDemo = context.getBean(ScopeDemo.class);

            scopeDemo.demonstrateScopes();

            System.out.println("\nSpring application operations completed.");

        } // ApplicationContext closes automatically here.

        System.out.println("\nSpring ApplicationContext closed.");
        System.out.println("==================================");
        System.out.println("       APPLICATION FINISHED");
        System.out.println("==================================");
    }
}