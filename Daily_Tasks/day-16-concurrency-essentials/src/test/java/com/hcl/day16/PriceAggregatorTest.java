package com.hcl.day16;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletionException;

import static com.hcl.day16.PriceAggregator.PriceQuote;
import static com.hcl.day16.PriceAggregator.SupplierOffer;
import static org.junit.jupiter.api.Assertions.*;

class PriceAggregatorTest {

    private List<SupplierOffer> normalSuppliers() {
        return List.of(
                new SupplierOffer("A", new BigDecimal("100"), 10, false),
                new SupplierOffer("B", new BigDecimal("200"), 10, false),
                new SupplierOffer("C", new BigDecimal("300"), 10, false)
        );
    }

    @Test
    void sequentialExecutionReturnsAllPrices() {
        PriceAggregator aggregator =
                new PriceAggregator(normalSuppliers());

        List<PriceQuote> results = aggregator.fetchSequentially();

        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(PriceQuote::successful));
        assertEquals(new BigDecimal("100"), results.get(0).price());
    }

    @Test
    void executorServiceReturnsAllPrices() {
        PriceAggregator aggregator =
                new PriceAggregator(normalSuppliers());

        List<PriceQuote> results =
                aggregator.fetchWithExecutorService();

        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(PriceQuote::successful));
    }

    @Test
    void completableFutureReturnsAllPrices() {
        PriceAggregator aggregator =
                new PriceAggregator(normalSuppliers());

        List<PriceQuote> results =
                aggregator.fetchWithCompletableFuture();

        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(PriceQuote::successful));
    }

    @Test
    void exceptionallyHandlesFailedSupplierWithoutCrashing() {
        PriceAggregator aggregator = new PriceAggregator(List.of(
                new SupplierOffer("A", new BigDecimal("100"), 10, false),
                new SupplierOffer("B", new BigDecimal("200"), 10, true),
                new SupplierOffer("C", new BigDecimal("300"), 10, false)
        ));

        List<PriceQuote> results =
                aggregator.fetchWithCompletableFuture();

        assertEquals(3, results.size());
        assertTrue(results.get(0).successful());
        assertFalse(results.get(1).successful());
        assertTrue(results.get(2).successful());
        assertEquals(BigDecimal.ZERO, results.get(1).price());
        assertTrue(results.get(1).message().contains("unavailable"));
    }

    @Test
    void thenApplyCalculatesTotalOfSuccessfulSuppliers() {
        PriceAggregator aggregator =
                new PriceAggregator(normalSuppliers());

        BigDecimal total = aggregator.calculateTotalAsync().join();

        assertEquals(new BigDecimal("600"), total);
    }

    @Test
    void thenCombineCalculatesFirstTwoSupplierTotal() {
        PriceAggregator aggregator =
                new PriceAggregator(normalSuppliers());

        BigDecimal total =
                aggregator.calculateFirstTwoTotalAsync().join();

        assertEquals(new BigDecimal("300"), total);
    }

    @Test
    void thenCombineHandlesFailureUsingSuccessfulPriceOnly() {
        PriceAggregator aggregator = new PriceAggregator(List.of(
                new SupplierOffer("A", new BigDecimal("100"), 10, false),
                new SupplierOffer("B", new BigDecimal("200"), 10, true)
        ));

        BigDecimal total =
                aggregator.calculateFirstTwoTotalAsync().join();

        assertEquals(new BigDecimal("100"), total);
    }

    @Test
    void rejectsEmptySupplierList() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PriceAggregator(List.of())
        );
    }

    @Test
    void rejectsNullSupplierList() {
        assertThrows(
                NullPointerException.class,
                () -> new PriceAggregator(null)
        );
    }

    @Test
    void rejectsNegativeDelay() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SupplierOffer(
                        "Invalid", BigDecimal.TEN, -1, false)
        );
    }
}