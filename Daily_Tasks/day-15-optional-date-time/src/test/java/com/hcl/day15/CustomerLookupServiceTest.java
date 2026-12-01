package com.hcl.day15;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CustomerLookupServiceTest {

    private CustomerLookupService service;

    @BeforeEach
    void setUp() {
        service = new CustomerLookupService(List.of(
                new Customer("C101", "Arun", "arun@example.com"),
                new Customer("C102", "Meera", "meera@example.com")
        ));
    }

    @Test
    void shouldFindExistingCustomer() {
        Optional<Customer> result = service.findById("C101");

        assertTrue(result.isPresent());
        assertEquals("Arun", result.orElseThrow().getName());
    }

    @Test
    void shouldReturnEmptyForMissingCustomer() {
        assertEquals(Optional.empty(), service.findById("C999"));
    }

    @Test
    void shouldThrowCustomExceptionForMissingRequiredCustomer() {
        assertThrows(CustomerNotFoundException.class,
                () -> service.findRequiredById("C999"));
    }

    @Test
    void shouldReturnCustomerEmail() {
        assertEquals("arun@example.com",
                service.findCustomerEmail("C101"));
    }

    @Test
    void shouldReturnFallbackEmailForMissingCustomer() {
        assertEquals("Email not available",
                service.findCustomerEmail("C999"));
    }

    @Test
    void shouldReturnCustomerCount() {
        assertEquals(2, service.getCustomerCount());
    }
}