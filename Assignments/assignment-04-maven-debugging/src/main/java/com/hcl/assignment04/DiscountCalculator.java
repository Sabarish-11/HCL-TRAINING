package com.hcl.assignment04;

public class DiscountCalculator {

    public static double calculateDiscountedPrice(
            double originalPrice,
            double discountPercent) {

        // Intentional logical defect for the debugging exercise.
        double discountAmount = originalPrice * discountPercent / 100.0;

        return originalPrice - discountAmount;
    }

    public static void main(String[] args) {
        double result = calculateDiscountedPrice(200.0, 10.0);
        System.out.println("Discounted price: " + result);
    }
}