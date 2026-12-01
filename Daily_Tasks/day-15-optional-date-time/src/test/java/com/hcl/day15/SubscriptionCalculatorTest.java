package com.hcl.day15;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SubscriptionCalculatorTest {

    @Test
    void shouldCalculateSubscriptionExpiryDate() {
        LocalDate start = LocalDate.of(2026, 1, 1);

        LocalDate expiry =
                SubscriptionCalculator.calculateExpiryDate(
                        start, Period.ofMonths(3));

        assertEquals(LocalDate.of(2026, 4, 1), expiry);
    }

    @Test
    void shouldCalculateDaysRemaining() {
        LocalDate current = LocalDate.of(2026, 1, 1);
        LocalDate expiry = LocalDate.of(2026, 1, 11);

        assertEquals(10,
                SubscriptionCalculator.calculateDaysRemaining(
                        expiry, current));
    }

    @Test
    void shouldReturnNegativeDaysForExpiredSubscription() {
        assertEquals(-5,
                SubscriptionCalculator.calculateDaysRemaining(
                        LocalDate.of(2026, 1, 5),
                        LocalDate.of(2026, 1, 10)));
    }

    @Test
    void shouldCalculateGracePeriodEnd() {
        LocalDate expiry = LocalDate.of(2026, 1, 31);

        assertEquals(
                LocalDate.of(2026, 2, 7),
                SubscriptionCalculator.calculateGracePeriodEnd(
                        expiry, Period.ofDays(7)));
    }

    @Test
    void shouldIdentifyDateInsideGracePeriod() {
        assertTrue(SubscriptionCalculator.isWithinGracePeriod(
                LocalDate.of(2026, 1, 10),
                LocalDate.of(2026, 1, 15),
                Period.ofDays(7)));
    }

    @Test
    void shouldRejectDateOutsideGracePeriod() {
        assertFalse(SubscriptionCalculator.isWithinGracePeriod(
                LocalDate.of(2026, 1, 10),
                LocalDate.of(2026, 1, 18),
                Period.ofDays(7)));
    }

    @Test
    void shouldConvertISTToUTCWithoutChangingInstant() {
        ZonedDateTime ist = ZonedDateTime.of(
                2026, 1, 1, 12, 0, 0, 0,
                ZoneId.of("Asia/Kolkata"));

        ZonedDateTime utc =
                SubscriptionCalculator.convertToUTC(ist);

        assertEquals(ist.toInstant(), utc.toInstant());
        assertEquals(ZoneId.of("UTC"), utc.getZone());
    }

    @Test
    void shouldConvertUTCToISTWithoutChangingInstant() {
        ZonedDateTime utc = ZonedDateTime.of(
                2026, 1, 1, 6, 30, 0, 0,
                ZoneId.of("UTC"));

        ZonedDateTime ist =
                SubscriptionCalculator.convertToIST(utc);

        assertEquals(utc.toInstant(), ist.toInstant());
        assertEquals(ZoneId.of("Asia/Kolkata"), ist.getZone());
    }

    @Test
    void shouldFormatDate() {
        assertEquals("01-01-2026",
                SubscriptionCalculator.formatDate(
                        LocalDate.of(2026, 1, 1)));
    }

    @Test
    void shouldRejectZeroSubscriptionPeriod() {
        assertThrows(IllegalArgumentException.class,
                () -> SubscriptionCalculator.calculateExpiryDate(
                        LocalDate.now(), Period.ZERO));
    }
}