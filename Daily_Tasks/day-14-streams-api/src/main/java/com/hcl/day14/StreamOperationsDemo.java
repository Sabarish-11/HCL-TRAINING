
package com.hcl.day14;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class StreamOperationsDemo {

    private StreamOperationsDemo() {
    }

    public static void run() {

        List<Order> orders = SalesDataGenerator.generateOrders();

        System.out.println("\n=== STREAM OPERATIONS DEMO ===");

        // 1. filter(), map(), sorted(), distinct(), limit()
        System.out.println("\n1. FILTER, MAP, SORTED, DISTINCT, LIMIT");

        List<String> products = orders.stream()
                .flatMap(order -> order.items().stream())
                .filter(item -> item.unitPrice()
                        .compareTo(new BigDecimal("1000")) > 0)
                .map(OrderItem::productName)
                .distinct()
                .sorted()
                .limit(5)
                .toList();

        products.forEach(System.out::println);

        // 2. reduce()
        System.out.println("\n2. REDUCE");

        BigDecimal totalRevenue = orders.stream()
                .flatMap(order -> order.items().stream())
                .map(OrderItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("Total revenue: " + totalRevenue);

        // 3. count()
        System.out.println("\n3. COUNT");

        long deliveredOrders = orders.stream()
                .filter(order -> order.status()
                        == OrderStatus.DELIVERED)
                .count();

        System.out.println("Delivered orders: " + deliveredOrders);

        // 4. anyMatch()
        System.out.println("\n4. ANY MATCH");

        boolean hasCancelledOrders = orders.stream()
                .anyMatch(order -> order.status()
                        == OrderStatus.CANCELLED);

        System.out.println(
                "Has cancelled orders: " + hasCancelledOrders);

        // 5. partitioningBy()
        System.out.println("\n5. PARTITIONING BY");

        Map<Boolean, List<Order>> deliveredPartition =
                orders.stream()
                        .collect(Collectors.partitioningBy(
                                order -> order.status()
                                        == OrderStatus.DELIVERED
                        ));

        System.out.println(
                "Delivered: " + deliveredPartition.get(true).size());

        System.out.println(
                "Not delivered: " + deliveredPartition.get(false).size());

        // 6. toMap()
        System.out.println("\n6. TO MAP");

        Map<String, String> customerOrderStatus =
                orders.stream()
                        .collect(Collectors.toMap(
                                Order::orderId,
                                order -> order.customerId()
                                        + " - " + order.status()
                        ));

        System.out.println(
                "Order status entries: "
                        + customerOrderStatus.size());

        // 7. summarizingDouble()
        System.out.println("\n7. SUMMARIZING DOUBLE");

        var revenueSummary = orders.stream()
                .flatMap(order -> order.items().stream())
                .collect(Collectors.summarizingDouble(
                        item -> item.subtotal().doubleValue()
                ));

        System.out.println(
                "Number of order items: "
                        + revenueSummary.getCount());

        System.out.println(
                "Total item revenue: "
                        + revenueSummary.getSum());

        System.out.println(
                "Average item subtotal: "
                        + revenueSummary.getAverage());

        System.out.println(
                "Minimum item subtotal: "
                        + revenueSummary.getMin());

        System.out.println(
                "Maximum item subtotal: "
                        + revenueSummary.getMax());

        // 8. Stream laziness
        System.out.println("\n8. STREAM LAZINESS");

        var lazyStream = orders.stream()
        .limit(5)
        .filter(order -> {
            System.out.println(
                    "Filtering: " + order.orderId());
            return order.status()
                    == OrderStatus.DELIVERED;
        });

        System.out.println("Stream created. No filtering yet.");

        long count = lazyStream.count();

        System.out.println(
                "Terminal operation executed. Count: " + count);

        System.out.println("\nStream operations demo complete.");
    }
}
