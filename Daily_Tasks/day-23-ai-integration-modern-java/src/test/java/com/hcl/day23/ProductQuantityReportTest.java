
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

class ProductQuantityReportTest {

    @Test
    void shouldCalculateTotalQuantityForEachProduct() {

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

        Map<String, Integer> actual =
                ProductQuantityReport.totalQuantitySoldByProduct(orders);

        Map<String, Integer> expected = Map.of(
                "Laptop", 2,
                "Mouse", 5,
                "Keyboard", 2,
                "Monitor", 2
        );

        assertEquals(expected, actual);
    }
}
