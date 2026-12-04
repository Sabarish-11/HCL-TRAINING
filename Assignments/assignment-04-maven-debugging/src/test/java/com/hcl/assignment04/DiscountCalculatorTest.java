package com.hcl.assignment04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscountCalculatorTest {

    @Test
    void calculatesTenPercentDiscount() {
        assertEquals(
                180.0,
                DiscountCalculator.calculateDiscountedPrice(200.0, 10.0),
                0.001
        );
    }

    @Test
    void calculatesTwentyFivePercentDiscount() {
        assertEquals(
                60.0,
                DiscountCalculator.calculateDiscountedPrice(80.0, 25.0),
                0.001
        );
    }

    @Test
    void handlesZeroPercentDiscount() {
        assertEquals(
                100.0,
                DiscountCalculator.calculateDiscountedPrice(100.0, 0.0),
                0.001
        );
    }
}