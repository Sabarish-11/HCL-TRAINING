package com.hcl.day16;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PriceAggregator {

    public record SupplierOffer(
            String name,
            BigDecimal price,
            long delayMillis,
            boolean shouldFail) {

        public SupplierOffer {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Supplier name is required");
            }
            Objects.requireNonNull(price, "Price is required");

            if (price.signum() < 0 || delayMillis < 0) {
                throw new IllegalArgumentException(
                        "Price and delay must not be negative");
            }
        }

        private PriceQuote fetchPrice() {
            try {
                Thread.sleep(delayMillis);

                if (shouldFail) {
                    throw new IllegalStateException(
                            name + " is temporarily unavailable");
                }

                return PriceQuote.success(name, price);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(
                        name + " request was interrupted", exception);
            }
        }
    }

    public record PriceQuote(
            String supplierName,
            BigDecimal price,
            boolean successful,
            String message) {

        private static PriceQuote success(String name, BigDecimal price) {
            return new PriceQuote(name, price, true, "Price received");
        }

        private static PriceQuote failure(String name, Throwable error) {
            return new PriceQuote(
                    name,
                    BigDecimal.ZERO,
                    false,
                    error.getMessage() == null
                            ? "Supplier request failed"
                            : error.getMessage());
        }
    }

    private final List<SupplierOffer> suppliers;

    public PriceAggregator(List<SupplierOffer> suppliers) {
        Objects.requireNonNull(suppliers, "Suppliers are required");

        if (suppliers.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one supplier is required");
        }

        this.suppliers = List.copyOf(suppliers);
    }

    // 1. Sequential execution: each supplier is contacted one after another.
    public List<PriceQuote> fetchSequentially() {
        return suppliers.stream()
                .map(SupplierOffer::fetchPrice)
                .toList();
    }

    // 2. ExecutorService + Callable + Future.
    // Future.get() blocks until each submitted task completes.
    public List<PriceQuote> fetchWithExecutorService() {
        ExecutorService executor =
                Executors.newFixedThreadPool(suppliers.size());

        try {
            List<Future<PriceQuote>> futures = suppliers.stream()
                    .map(supplier -> executor.submit(
                            (Callable<PriceQuote>) supplier::fetchPrice))
                    .toList();

            return futures.stream()
                    .map(this::getFutureResult)
                    .toList();

        } finally {
            executor.shutdownNow();
        }
    }

    private PriceQuote getFutureResult(Future<PriceQuote> future) {
        try {
            return future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Price aggregation was interrupted", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException(
                    "A supplier request failed", exception.getCause());
        }
    }

    // 3. CompletableFuture + supplyAsync + allOf + thenApply.
    // exceptionally handles an individual supplier failure.
    public CompletableFuture<List<PriceQuote>>
    fetchWithCompletableFutureAsync() {

        ExecutorService executor =
                Executors.newFixedThreadPool(suppliers.size());

        List<CompletableFuture<PriceQuote>> futures = suppliers.stream()
                .map(supplier ->
                        CompletableFuture.supplyAsync(
                                        supplier::fetchPrice, executor)
                                .exceptionally(error ->
                                        PriceQuote.failure(
                                                supplier.name(),
                                                rootCause(error))))
                .toList();

        CompletableFuture<Void> allCompleted =
                CompletableFuture.allOf(
                        futures.toArray(new CompletableFuture<?>[0]));

        return allCompleted
                .thenApply(ignored ->
                        futures.stream()
                                .map(CompletableFuture::join)
                                .toList())
                .whenComplete((result, error) -> executor.shutdown());
    }

    public List<PriceQuote> fetchWithCompletableFuture() {
        return fetchWithCompletableFutureAsync().join();
    }

    // thenApply transforms the completed supplier results into a total.
    public CompletableFuture<BigDecimal> calculateTotalAsync() {
        return fetchWithCompletableFutureAsync()
                .thenApply(quotes -> quotes.stream()
                        .filter(PriceQuote::successful)
                        .map(PriceQuote::price)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    // thenCombine combines the results of two independent suppliers.
    public CompletableFuture<BigDecimal> calculateFirstTwoTotalAsync() {
        if (suppliers.size() < 2) {
            return CompletableFuture.failedFuture(
                    new IllegalStateException(
                            "At least two suppliers are required"));
        }

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CompletableFuture<PriceQuote> first =
                createSafeFuture(suppliers.get(0), executor);

        CompletableFuture<PriceQuote> second =
                createSafeFuture(suppliers.get(1), executor);

        return first.thenCombine(second, (a, b) ->
                        safePrice(a).add(safePrice(b)))
                .whenComplete((result, error) -> executor.shutdown());
    }

    private CompletableFuture<PriceQuote> createSafeFuture(
            SupplierOffer supplier, ExecutorService executor) {

        return CompletableFuture.supplyAsync(
                        supplier::fetchPrice, executor)
                .exceptionally(error ->
                        PriceQuote.failure(supplier.name(), rootCause(error)));
    }

    private BigDecimal safePrice(PriceQuote quote) {
        return quote.successful() ? quote.price() : BigDecimal.ZERO;
    }

    private Throwable rootCause(Throwable error) {
        Throwable cause = error;

        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        return cause;
    }
}