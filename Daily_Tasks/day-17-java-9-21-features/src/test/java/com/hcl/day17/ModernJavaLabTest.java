
package com.hcl.day17;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ModernJavaLabTest {

    @Test
    void shouldCalculateCircleArea() {
        var circle = new ModernJavaLab.Circle(5);

        assertEquals(
                Math.PI * 25,
                ModernJavaLab.calculateArea(circle),
                0.001
        );
    }

    @Test
    void shouldCalculateRectangleArea() {
        var rectangle = new ModernJavaLab.Rectangle(10, 4);

        assertEquals(
                40.0,
                ModernJavaLab.calculateArea(rectangle),
                0.001
        );
    }

    @Test
    void shouldCalculateTriangleArea() {
        var triangle = new ModernJavaLab.Triangle(8, 6);

        assertEquals(
                24.0,
                ModernJavaLab.calculateArea(triangle),
                0.001
        );
    }

    @Test
    void shouldRejectInvalidCircleRadius() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ModernJavaLab.Circle(-5)
        );
    }

    @Test
    void shouldRejectInvalidRectangleDimensions() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ModernJavaLab.Rectangle(0, 4)
        );
    }

    @Test
    void shouldRejectInvalidTriangleDimensions() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ModernJavaLab.Triangle(8, -2)
        );
    }

    @Test
    void shouldTrimInvoiceCustomerName() {
        var invoice = new ModernJavaLab.Invoice(
                1001,
                "  Sabarish  ",
                2500.00
        );

        assertEquals("Sabarish", invoice.customerName());
    }

    @Test
    void shouldRejectBlankInvoiceCustomerName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ModernJavaLab.Invoice(1001, "   ", 2500.00)
        );
    }
}
