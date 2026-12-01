
package com.hcl.day14;

import java.math.BigDecimal;
import java.util.Objects;

public record OrderItem(
        String productName,
        String category,
        BigDecimal unitPrice,
        int quantity) {

    public OrderItem {
        productName = requireText(productName, "productName");
        category = requireText(category, "category");
        Objects.requireNonNull(unitPrice, "unitPrice");

        if (unitPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Unit price cannot be negative");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);

        if (value.isBlank()) {
            throw new IllegalArgumentException(
                    field + " cannot be blank");
        }

        return value.trim();
    }

    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
