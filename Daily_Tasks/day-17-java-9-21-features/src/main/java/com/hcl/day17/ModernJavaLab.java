
package com.hcl.day17;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class ModernJavaLab {

    // Record with compact constructor and validation
    record Circle(double radius) implements Shape {
        Circle {
            if (radius <= 0) {
                throw new IllegalArgumentException(
                        "Circle radius must be positive."
                );
            }
        }
    }

    record Rectangle(double length, double width) implements Shape  {
        Rectangle {
            if (length <= 0 || width <= 0) {
                throw new IllegalArgumentException(
                        "Rectangle dimensions must be positive."
                );
            }
        }
    }

    record Triangle(double base, double height) implements Shape {
        Triangle {
            if (base <= 0 || height <= 0) {
                throw new IllegalArgumentException(
                        "Triangle dimensions must be positive."
                );
            }
        }
    }

    // Sealed interface restricts permitted implementations
    sealed interface Shape permits Circle, Rectangle, Triangle {
    }

    // Pattern matching with an exhaustive switch expression
    static double calculateArea(Shape shape) {
        return switch (shape) {
            case Circle circle ->
                    Math.PI * circle.radius() * circle.radius();

            case Rectangle rectangle ->
                    rectangle.length() * rectangle.width();

            case Triangle triangle ->
                    0.5 * triangle.base() * triangle.height();
        };
    }

    // Record for invoice details
    record Invoice(
            int invoiceNumber,
            String customerName,
            double amount
    ) {
        Invoice {
            if (invoiceNumber <= 0) {
                throw new IllegalArgumentException(
                        "Invoice number must be positive."
                );
            }

            customerName = customerName.strip();

            if (customerName.isBlank()) {
                throw new IllegalArgumentException(
                        "Customer name cannot be blank."
                );
            }

            if (amount < 0) {
                throw new IllegalArgumentException(
                        "Invoice amount cannot be negative."
                );
            }
        }
    }

    public static void main(String[] args) {

        System.out.println("JAVA 9-21 FEATURES LAB");
        System.out.println("======================");

        // var: local variable type inference
        var shapes = List.of(
                new Circle(5),
                new Rectangle(10, 4),
                new Triangle(8, 6)
        );

        System.out.println("\n1. SHAPE AREAS");

        for (var shape : shapes) {
            System.out.printf(
                    "%s area: %.2f%n",
                    shape.getClass().getSimpleName(),
                    calculateArea(shape)
            );
        }

        // Invoice email using a text block
        var invoice = new Invoice(
                1001,
                "  Sabarish  ",
                2500.00
        );

        var email = """
                Hello %s,

                Your invoice #%d has been generated.
                Total Amount: Rs. %.2f

                Thank you for your business!
                """.formatted(
                invoice.customerName(),
                invoice.invoiceNumber(),
                invoice.amount()
        );

        System.out.println("\n2. INVOICE EMAIL");
        System.out.println(email);

        // Immutable List
        var students = List.of("Arun", "Bala", "Charan");

        System.out.println("3. IMMUTABLE COLLECTIONS");
        System.out.println("Students: " + students);

        try {
            students.add("Divya");
        } catch (UnsupportedOperationException exception) {
            System.out.println(
                    "List.of() is immutable: modification not allowed."
            );
        }

        // Immutable Set
        var departments = Set.of("IT", "HR", "Finance");
        System.out.println("Departments: " + departments);

        // Immutable Map
        var fees = Map.of(
                "Java", 5000,
                "Python", 4000,
                "SQL", 3000
        );

        System.out.println("Course fees: " + fees);

        System.out.println("\n4. MODERN STRING METHODS");

        var userInput = "   Java 21 Features   ";
        System.out.println("Original: [" + userInput + "]");
        System.out.println("After strip(): [" + userInput.strip() + "]");

        var blankInput = "     ";
        System.out.println(
                "Is blank input? " + blankInput.isBlank()
        );

        var message = """
                Records
                Sealed Classes
                Switch Expressions
                Text Blocks
                """;

        System.out.println("\nText block lines:");

        message.lines().forEach(System.out::println);

        System.out.println("\nRepeat method:");
        System.out.println("Java ".repeat(3));

        System.out.println("\n5. VALIDATION");

        try {
            new Circle(-5);
        } catch (IllegalArgumentException exception) {
            System.out.println(
                    "Invalid circle: " + exception.getMessage()
            );
        }

        System.out.println("\nAll Java 9-21 demonstrations completed.");
    }
}
