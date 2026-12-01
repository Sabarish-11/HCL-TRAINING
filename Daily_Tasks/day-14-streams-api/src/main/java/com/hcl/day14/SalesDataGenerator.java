
package com.hcl.day14;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class SalesDataGenerator {

    private static final int ORDER_COUNT = 1_000;

    private static final String[] CUSTOMERS = {
            "C001", "C002", "C003", "C004", "C005",
            "C006", "C007", "C008", "C009", "C010"
    };

    private static final String[][] PRODUCTS = {
            {"Laptop", "Electronics", "50000.00"},
            {"Mouse", "Electronics", "750.00"},
            {"Keyboard", "Electronics", "1500.00"},
            {"Notebook", "Stationery", "100.00"},
            {"Pen", "Stationery", "25.00"},
            {"Chair", "Furniture", "4500.00"},
            {"Desk", "Furniture", "8000.00"},
            {"Bottle", "Accessories", "500.00"}
    };

    private static final OrderStatus[] STATUSES =
            OrderStatus.values();

    private SalesDataGenerator() {
    }

    public static List<Order> generateOrders() {
        Random random = new Random(42);
        List<Order> orders = new ArrayList<>();

        for (int i = 1; i <= ORDER_COUNT; i++) {
            List<OrderItem> items = new ArrayList<>();

            int itemCount = random.nextInt(4) + 1;

            for (int j = 0; j < itemCount; j++) {
                String[] product =
                        PRODUCTS[random.nextInt(PRODUCTS.length)];

                int quantity = random.nextInt(3) + 1;

                items.add(new OrderItem(
                        product[0],
                        product[1],
                        new BigDecimal(product[2]),
                        quantity
                ));
            }

            orders.add(new Order(
                    "ORD%04d".formatted(i),
                    CUSTOMERS[random.nextInt(CUSTOMERS.length)],
                    items,
                    STATUSES[random.nextInt(STATUSES.length)],
                    LocalDate.of(2026, 1, 1)
                            .plusDays(random.nextInt(365))
            ));
        }

        return List.copyOf(orders);
    }
}
