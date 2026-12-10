
package com.hcl.day23;

import com.hcl.day14.Order;
import com.hcl.day14.OrderItem;
import com.hcl.day14.OrderStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class HighValueDeliveredOrderReport {

    public static List<Map.Entry<Order, BigDecimal>>
            deliveredOrdersAboveThreshold(
                    List<Order> orders, BigDecimal threshold) {

        Objects.requireNonNull(orders, "orders");
        Objects.requireNonNull(threshold, "threshold");

        return orders.stream()
                .filter(order -> order.status() == OrderStatus.DELIVERED)
                .map(order -> Map.entry(
                        order,
                        order.items().stream()
                                .map(OrderItem::subtotal)
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                ))
                .filter(entry ->
                        entry.getValue().compareTo(threshold) > 0)
                .sorted(Map.Entry.<Order, BigDecimal>
                        comparingByValue().reversed())
                .toList();
    }
}
