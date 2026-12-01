
package com.hcl.day14;

import java.util.List;
import java.util.Map;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {

        List<Order> orders = SalesDataGenerator.generateOrders();
        SalesAnalytics analytics = new SalesAnalytics(orders);

        System.out.println("=== DAY 14: STREAMS API ===");
        System.out.println("Total orders: " + orders.size());

        // 1. Revenue by category
        System.out.println("\n1. REVENUE BY CATEGORY");

        analytics.revenueByCategory().forEach(
                (category, revenue) ->
                        System.out.printf("%s: ₹%.2f%n",
                                category, revenue)
        );

        // 2. Top three customers
        System.out.println("\n2. TOP THREE CUSTOMERS");

        analytics.topThreeCustomers().forEach(
                entry -> System.out.printf("%s: ₹%s%n",
                        entry.getKey(), entry.getValue())
        );

        // 3. Orders grouped by status
        System.out.println("\n3. ORDERS BY STATUS");

        Map<OrderStatus, List<Order>> ordersByStatus =
                analytics.ordersByStatus();

        ordersByStatus.forEach(
                (status, statusOrders) ->
                        System.out.println(
                                status + ": " + statusOrders.size())
        );

        // 4. Average basket size
        System.out.println("\n4. AVERAGE BASKET SIZE");

        System.out.printf("%.2f items per order%n",
                analytics.averageBasketSize());

        // 5. Joined product names
        System.out.println("\n5. PRODUCT LIST");

        System.out.println(analytics.joinedProductNames());

        // 6. Sequential versus parallel performance
        System.out.println("\n6. SEQUENTIAL VS PARALLEL");

        Map<String, Long> timings =
                analytics.compareSequentialAndParallel();

        System.out.printf("Sequential: %.3f ms%n",
                timings.get("sequentialNanos") / 1_000_000.0);

        System.out.printf("Parallel: %.3f ms%n",
                timings.get("parallelNanos") / 1_000_000.0);

        System.out.println("\nDemo complete.");
            // 7. Additional Streams API concepts
        StreamOperationsDemo.run();
    }
}
