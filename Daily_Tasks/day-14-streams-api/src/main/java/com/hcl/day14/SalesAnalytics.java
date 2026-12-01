
package com.hcl.day14;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public final class SalesAnalytics {

    private final List<Order> orders;

    public SalesAnalytics(List<Order> orders) {
        Objects.requireNonNull(orders, "orders");
        this.orders = List.copyOf(orders);
    }

    // 1. Calculate revenue grouped by product category.
    public Map<String, Double> revenueByCategory() {
        return orders.stream()
                .flatMap(order -> order.items().stream())
                .collect(Collectors.groupingBy(
                        OrderItem::category,
                        Collectors.summingDouble(
                                item -> item.subtotal().doubleValue()
                        )
                ));
    }


    // 2. Find the top three customers by total spending.
    public List<Map.Entry<String, BigDecimal>> topThreeCustomers() {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::customerId,
                        Collectors.flatMapping(
                                order -> order.items().stream(),
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        OrderItem::subtotal,
                                        BigDecimal::add
                                )
                        )
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue(
                        Comparator.reverseOrder()))
                .limit(3)
                .toList();
    }

    // 3. Partition orders into completed and non-completed orders.
    public Map<OrderStatus, List<Order>> ordersByStatus() {
        return orders.stream()
                .collect(Collectors.groupingBy(Order::status));
    }


    // 4. Calculate average basket size (items per order).
    public double averageBasketSize() {
        return orders.stream()
                .mapToInt(order -> order.items().stream()
                        .mapToInt(OrderItem::quantity)
                        .sum())
                .average()
                .orElse(0.0);
    }

    // 5. Create a comma-joined list of distinct product names.
    public String joinedProductNames() {
        return orders.stream()
                .flatMap(order -> order.items().stream())
                .map(OrderItem::productName)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
    }

    // 6. Measure sequential and parallel CPU-heavy mapping.
    public Map<String, Long> compareSequentialAndParallel() {
        long sequentialStart = System.nanoTime();

        long sequentialResult = orders.stream()
                .mapToLong(this::cpuHeavyCalculation)
                .sum();

        long sequentialTime = System.nanoTime() - sequentialStart;

        long parallelStart = System.nanoTime();

        long parallelResult = orders.parallelStream()
                .mapToLong(this::cpuHeavyCalculation)
                .sum();

        long parallelTime = System.nanoTime() - parallelStart;

        if (sequentialResult != parallelResult) {
            throw new IllegalStateException(
                    "Sequential and parallel results do not match");
        }

        return Map.of(
                "sequentialNanos", sequentialTime,
                "parallelNanos", parallelTime
        );
    }

    private long cpuHeavyCalculation(Order order) {
        long result = 0;

        for (int i = 1; i <= 10_000; i++) {
            result += (long) i * order.items().size();
        }

        return result;
    }

}
