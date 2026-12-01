package com.hcl.day15;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CustomerLookupService {

    private final Map<String, Customer> customers;

    public CustomerLookupService(Collection<Customer> customers) {
        Objects.requireNonNull(customers, "Customer collection cannot be null");

        this.customers = customers.stream()
                .map(customer -> Objects.requireNonNull(
                        customer, "Customer cannot be null"))
                .collect(Collectors.toUnmodifiableMap(
                        Customer::getId,
                        Function.identity()));
    }

    public Optional<Customer> findById(String customerId) {
        Objects.requireNonNull(customerId, "Customer ID cannot be null");
        return Optional.ofNullable(customers.get(customerId));
    }

    public Customer findRequiredById(String customerId) {
        return findById(customerId)
                .orElseThrow(() ->
                        new CustomerNotFoundException(customerId));
    }

    public String findCustomerEmail(String customerId) {
        return findById(customerId)
                .map(Customer::getEmail)
                .orElse("Email not available");
    }

    public int getCustomerCount() {
        return customers.size();
    }
}