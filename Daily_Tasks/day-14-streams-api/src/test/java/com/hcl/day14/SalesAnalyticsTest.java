
package com.hcl.day14;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SalesAnalyticsTest {

    private SalesAnalytics analytics;

    @BeforeEach
    void setUp() {
        List<Order> orders = List.of(
                new Order(
                        "ORD001",
                        "C001",
                        List.of(
                                new OrderItem("Laptop", "Electronics",
                                        new BigDecimal("50000.00"), 1),
                                new OrderItem("Mouse", "Electronics",
                                        new BigDecimal("750.00"), 2)
                        ),
                        OrderStatus.DELIVERED,
                        LocalDate.of(2026, 1, 10)
                ),
                new Order(
                        "ORD002",
                        "C002",
                        List.of(
                                new OrderItem("Notebook", "Stationery",
                                        new BigDecimal("100.00"), 5)
                        ),
                        OrderStatus.PENDING,
                        LocalDate.of(2026, 1, 11)
                ),
                new Order(
                        "ORD003",
                        "C001",
                        List.of(
                                new OrderItem("Chair", "Furniture",
                                        new BigDecimal("4500.00"), 2)
                        ),
                        OrderStatus.SHIPPED,
                        LocalDate.of(2026, 1, 12)
                )
        );

        analytics = new SalesAnalytics(orders);
    }

    @Test
    void shouldCalculateRevenueByCategory() {
        Map<String, Double> revenue =
                analytics.revenueByCategory();

        assertEquals(51500.0, revenue.get("Electronics"), 0.001);
        assertEquals(500.0, revenue.get("Stationery"), 0.001);
        assertEquals(9000.0, revenue.get("Furniture"), 0.001);
    }

    @Test
    void shouldReturnTopThreeCustomers() {
        var topCustomers = analytics.topThreeCustomers();

        assertEquals(2, topCustomers.size());
        assertEquals("C001", topCustomers.get(0).getKey());
        assertEquals(
                new BigDecimal("60500.00"),
                topCustomers.get(0).getValue()
        );
        assertEquals("C002", topCustomers.get(1).getKey());
        assertEquals(
                new BigDecimal("500.00"),
                topCustomers.get(1).getValue()
        );
    }

    @Test
    void shouldGroupOrdersByStatus() {
        Map<OrderStatus, List<Order>> result =
                analytics.ordersByStatus();

        assertEquals(1, result.get(OrderStatus.DELIVERED).size());
        assertEquals(1, result.get(OrderStatus.PENDING).size());
        assertEquals(1, result.get(OrderStatus.SHIPPED).size());
    }

    @Test
    void shouldCalculateAverageBasketSize() {
        // Total units: 3 + 5 + 2 = 10
        // Total orders: 3
        // Average: 10 / 3 = 3.333...
        assertEquals(
                10.0 / 3.0,
                analytics.averageBasketSize(),
                0.001
        );
    }

    @Test
    void shouldReturnDistinctSortedProductNames() {
        assertEquals(
                "Chair, Laptop, Mouse, Notebook",
                analytics.joinedProductNames()
        );
    }

    @Test
    void shouldCompareSequentialAndParallelExecution() {
        Map<String, Long> timings =
                analytics.compareSequentialAndParallel();

        assertTrue(timings.containsKey("sequentialNanos"));
        assertTrue(timings.containsKey("parallelNanos"));

        assertTrue(timings.get("sequentialNanos") >= 0);
        assertTrue(timings.get("parallelNanos") >= 0);
    }
}
