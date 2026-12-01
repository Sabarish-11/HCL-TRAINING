
package com.hcl.day14;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record Order(
        String orderId,
        String customerId,
        List<OrderItem> items,
        OrderStatus status,
        LocalDate orderDate) {

    public Order {
        orderId = requireText(orderId, "orderId");
        customerId = requireText(customerId, "customerId");
        Objects.requireNonNull(items, "items");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(orderDate, "orderDate");

        items = List.copyOf(items);

        if (items.isEmpty()) {
            throw new IllegalArgumentException(
                    "An order must contain at least one item");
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
}
