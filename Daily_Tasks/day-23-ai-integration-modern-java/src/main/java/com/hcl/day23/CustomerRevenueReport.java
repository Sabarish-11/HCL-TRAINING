
package com.hcl.day23;

import com.hcl.day14.Order;
import com.hcl.day14.OrderItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CustomerRevenueReport {

    public static Map<String, BigDecimal> totalRevenueByCustomer(
            List<Order> orders) {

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
                ));
    }
}
