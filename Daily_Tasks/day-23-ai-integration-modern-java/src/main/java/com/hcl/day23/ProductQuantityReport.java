
package com.hcl.day23;

import com.hcl.day14.Order;
import com.hcl.day14.OrderItem;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ProductQuantityReport {

    public static Map<String, Integer> totalQuantitySoldByProduct(
            List<Order> orders) {

        return orders.stream()
                .flatMap(order -> order.items().stream())
                .collect(Collectors.groupingBy(
                        OrderItem::productName,
                        Collectors.summingInt(OrderItem::quantity)
                ));
    }
}
