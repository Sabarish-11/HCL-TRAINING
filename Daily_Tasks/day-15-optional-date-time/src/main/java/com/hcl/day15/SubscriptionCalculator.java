package com.hcl.day15;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class SubscriptionCalculator {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final ZoneId UTC = ZoneId.of("UTC");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private SubscriptionCalculator() {
    }

    public static LocalDate calculateExpiryDate(
            LocalDate startDate, Period subscriptionPeriod) {

        Objects.requireNonNull(startDate, "Start date cannot be null");
        Objects.requireNonNull(subscriptionPeriod, "Subscription period cannot be null");

        if (subscriptionPeriod.isNegative() || subscriptionPeriod.isZero()) {
            throw new IllegalArgumentException(
                    "Subscription period must be positive");
        }

        return startDate.plus(subscriptionPeriod);
    }

    public static long calculateDaysRemaining(
            LocalDate expiryDate, LocalDate currentDate) {

        Objects.requireNonNull(expiryDate, "Expiry date cannot be null");
        Objects.requireNonNull(currentDate, "Current date cannot be null");

        return ChronoUnit.DAYS.between(currentDate, expiryDate);
    }

    public static LocalDate calculateGracePeriodEnd(
            LocalDate expiryDate, Period gracePeriod) {

        Objects.requireNonNull(expiryDate, "Expiry date cannot be null");
        Objects.requireNonNull(gracePeriod, "Grace period cannot be null");

        if (gracePeriod.isNegative()) {
            throw new IllegalArgumentException(
                    "Grace period cannot be negative");
        }

        return expiryDate.plus(gracePeriod);
    }

    public static boolean isWithinGracePeriod(
            LocalDate expiryDate,
            LocalDate currentDate,
            Period gracePeriod) {

        Objects.requireNonNull(currentDate, "Current date cannot be null");

        LocalDate graceEnd = calculateGracePeriodEnd(
                expiryDate, gracePeriod);

        return currentDate.isAfter(expiryDate)
                && !currentDate.isAfter(graceEnd);
    }

    public static ZonedDateTime convertToUTC(ZonedDateTime dateTime) {
        Objects.requireNonNull(dateTime, "Date-time cannot be null");
        return dateTime.withZoneSameInstant(UTC);
    }

    public static ZonedDateTime convertToIST(ZonedDateTime dateTime) {
        Objects.requireNonNull(dateTime, "Date-time cannot be null");
        return dateTime.withZoneSameInstant(IST);
    }

    public static Instant toInstant(ZonedDateTime dateTime) {
        Objects.requireNonNull(dateTime, "Date-time cannot be null");
        return dateTime.toInstant();
    }

    public static long calculateDurationInHours(
            ZonedDateTime start, ZonedDateTime end) {

        Objects.requireNonNull(start, "Start cannot be null");
        Objects.requireNonNull(end, "End cannot be null");

        return Duration.between(start, end).toHours();
    }

    public static String formatDate(LocalDate date) {
        Objects.requireNonNull(date, "Date cannot be null");
        return date.format(DATE_FORMAT);
    }
}