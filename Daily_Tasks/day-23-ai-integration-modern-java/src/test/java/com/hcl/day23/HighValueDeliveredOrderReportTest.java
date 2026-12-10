
package com.hcl.day23;

import com.hcl.day14.Order;
import com.hcl.day14.OrderItem;
import com.hcl.day14.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HighValueDeliveredOrderReportTest {

    @Test
    void shouldReturnDeliveredOrdersAboveThresholdInDescendingOrder() {

        List<Order> orders = List.of(
                new Order("ORD001", "C001", List.of(
                        new OrderItem("Laptop", "Electronics",
                                new BigDecimal("1000.00"), 1),
                        new OrderItem("Mouse", "Electronics",
                                new BigDecimal("25.00"), 2)
                ), OrderStatus.DELIVERED, LocalDate.of(2026, 12, 1)),

                new Order("ORD002", "C002", List.of(
                        new OrderItem("Laptop", "Electronics",
                                new BigDecimal("1000.00"), 1),
                        new OrderItem("Keyboard", "Electronics",
                                new BigDecimal("50.00"), 1)
                ), OrderStatus.PENDING, LocalDate.of(2026, 12, 2)),

                new Order("ORD003", "C001", List.of(
                        new OrderItem("Mouse", "Electronics",
                                new BigDecimal("25.00"), 3),
                        new OrderItem("Keyboard", "Electronics",
                                new BigDecimal("50.00"), 1)
                ), OrderStatus.DELIVERED, LocalDate.of(2026, 12, 3)),

                new Order("ORD004", "C003", List.of(
                        new OrderItem("Monitor", "Electronics",
                                new BigDecimal("200.00"), 2)
                ), OrderStatus.CANCELLED, LocalDate.of(2026, 12, 4))
        );

        List<Map.Entry<Order, BigDecimal>> actual =
                HighValueDeliveredOrderReport.deliveredOrdersAboveThreshold(
                        orders, new BigDecimal("100.00"));

        assertEquals(2, actual.size());

        assertEquals("ORD001", actual.get(0).getKey().orderId());
        assertEquals(
                new BigDecimal("1050.00"),
                actual.get(0).getValue());

        assertEquals("ORD003", actual.get(1).getKey().orderId());
        assertEquals(
                new BigDecimal("125.00"),
                actual.get(1).getValue());
    }
}