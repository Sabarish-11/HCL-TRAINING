package com.hcl.day15;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        System.out.println("===== DAY 15: OPTIONAL & DATE/TIME =====");

        LocalDate startDate = LocalDate.now();
        LocalDate expiryDate =
                SubscriptionCalculator.calculateExpiryDate(
                        startDate, Period.ofMonths(3));

        LocalDate graceEnd =
                SubscriptionCalculator.calculateGracePeriodEnd(
                        expiryDate, Period.ofDays(7));

        System.out.println("\n--- Subscription Calculator ---");
        System.out.println("Start date: " + startDate);
        System.out.println("Expiry date: "
                + SubscriptionCalculator.formatDate(expiryDate));
        System.out.println("Days remaining: "
                + SubscriptionCalculator.calculateDaysRemaining(
                        expiryDate, LocalDate.now()));
        System.out.println("Grace period ends: " + graceEnd);

        ZonedDateTime istTime =
                ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));

        System.out.println("\n--- Time Zone Conversion ---");
        System.out.println("IST: " + istTime);
        System.out.println("UTC: "
                + SubscriptionCalculator.convertToUTC(istTime));

        CustomerLookupService service =
                new CustomerLookupService(List.of(
                        new Customer("C101", "Arun", "arun@example.com"),
                        new Customer("C102", "Meera", "meera@example.com")
                ));

        System.out.println("\n--- Optional Customer Lookup ---");

        service.findById("C101")
                .ifPresent(System.out::println);

        System.out.println("Unknown customer email: "
                + service.findCustomerEmail("C999"));

        try {
            service.findRequiredById("C999");
        } catch (CustomerNotFoundException exception) {
            System.out.println("Custom exception: "
                    + exception.getMessage());
        }
    }
}