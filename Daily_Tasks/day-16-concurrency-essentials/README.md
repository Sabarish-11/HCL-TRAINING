# Day 16 - Concurrency Essentials

## Topic

- Threads vs executors
- Callable vs Runnable
- Future.get() and blocking
- CompletableFuture basics
- supplyAsync()
- thenApply()
- thenCombine()
- allOf()
- exceptionally()
- When asynchronous execution helps

## Price Aggregator

The application simulates three price suppliers with different response delays.

It compares three approaches:

1. Sequential execution: requests run one after another.
2. ExecutorService: Callable tasks run in a thread pool and results are read using Future.get().
3. CompletableFuture: supplier requests run asynchronously and allOf() waits for completion.

The application measures and displays execution times.

## Failure handling

One simulated supplier is configured to fail. exceptionally() converts that failure into a failed PriceQuote result. The other supplier results remain available, and the application calculates a total from successful suppliers only.

## Additional CompletableFuture operations

- thenApply(): calculates the total from completed supplier results.
- thenCombine(): combines the prices of two independent suppliers.
- allOf(): waits for all supplier requests.
- exceptionally(): handles an individual supplier failure.

## Run

Requirements: Java 21 and Maven.

Run tests:

    mvn test

Run application:

    mvn package
    java -cp target/classes com.hcl.day16.Main

## Expected behavior

- Sequential execution takes approximately the sum of all supplier delays.
- ExecutorService and CompletableFuture execute supplier requests concurrently.
- Concurrent execution should be faster for these simulated I/O-bound requests.
- One supplier failure is handled without crashing the CompletableFuture aggregation.

Exact execution times depend on the computer and current system load.