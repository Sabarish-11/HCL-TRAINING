package com.hcl.day16;

import java.math.BigDecimal;
import java.util.List;

import static com.hcl.day16.PriceAggregator.PriceQuote;
import static com.hcl.day16.PriceAggregator.SupplierOffer;

public class Main {

    public static void main(String[] args) {

        List<SupplierOffer> suppliers = List.of(
                new SupplierOffer("Supplier A",
                        new BigDecimal("1250.00"), 1200, false),
                new SupplierOffer("Supplier B",
                        new BigDecimal("1199.50"), 1500, false),
                new SupplierOffer("Supplier C",
                        new BigDecimal("1300.00"), 1800, false)
        );

        PriceAggregator aggregator = new PriceAggregator(suppliers);

        System.out.println("===== DAY 16: CONCURRENCY ESSENTIALS =====");

        long sequentialTime = measure("Sequential Execution",
                aggregator::fetchSequentially);

        long executorTime = measure("ExecutorService + Callable + Future",
                aggregator::fetchWithExecutorService);

        long completableTime = measure("CompletableFuture + allOf",
                aggregator::fetchWithCompletableFuture);

        System.out.println("\n===== TIMING COMPARISON =====");
        System.out.println("Sequential:       " + sequentialTime + " ms");
        System.out.println("ExecutorService:  " + executorTime + " ms");
        System.out.println("CompletableFuture:" + completableTime + " ms");

        System.out.println("\n===== thenApply: TOTAL PRICE =====");
        BigDecimal total = aggregator.calculateTotalAsync().join();
        System.out.println("Combined total: " + total);

        System.out.println("\n===== thenCombine: FIRST TWO SUPPLIERS =====");
        BigDecimal pairTotal =
                aggregator.calculateFirstTwoTotalAsync().join();
        System.out.println("First two supplier total: " + pairTotal);

        System.out.println("\n===== exceptionally: FAILURE HANDLING =====");

        PriceAggregator failingAggregator = new PriceAggregator(List.of(
                new SupplierOffer("Supplier A",
                        new BigDecimal("1250.00"), 800, false),
                new SupplierOffer("Supplier B",
                        new BigDecimal("1199.50"), 1000, true),
                new SupplierOffer("Supplier C",
                        new BigDecimal("1300.00"), 1200, false)
        ));

        List<PriceQuote> failureResults =
                failingAggregator.fetchWithCompletableFuture();

        printQuotes(failureResults);

        BigDecimal successfulTotal = failureResults.stream()
                .filter(PriceQuote::successful)
                .map(PriceQuote::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("Total from successful suppliers: "
                + successfulTotal);
    }

    private static long measure(
            String label,
            java.util.function.Supplier<List<PriceQuote>> operation) {

        long start = System.nanoTime();
        List<PriceQuote> results = operation.get();
        long elapsed = (System.nanoTime() - start) / 1_000_000;

        System.out.println("\n--- " + label + " ---");
        printQuotes(results);
        System.out.println("Execution time: " + elapsed + " ms");

        return elapsed;
    }

    private static void printQuotes(List<PriceQuote> quotes) {
        quotes.forEach(quote -> {
            if (quote.successful()) {
                System.out.println(quote.supplierName()
                        + " -> Rs. " + quote.price());
            } else {
                System.out.println(quote.supplierName()
                        + " -> FAILED: " + quote.message());
            }
        });
    }
}