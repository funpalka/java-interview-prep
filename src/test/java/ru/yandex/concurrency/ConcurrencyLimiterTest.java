
package ru.yandex.concurrency;

import org.junit.jupiter.api.Test;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrencyLimiterTest {

    @Test
    void shouldNotExceedMaxConcurrentCalls() throws Exception {
        int maxConcurrentCalls = 3;

        ConcurrencyLimiter limiter =
                new ConcurrencyLimiter(maxConcurrentCalls);

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        CountDownLatch start = new CountDownLatch(1);

        try {
            Future<String>[] futures = new Future[3];

            for (int i = 0; i < futures.length; i++) {
                futures[i] = executor.submit(() -> {
                    start.await();
                    return limiter.apply(() -> {});
                });
            }

            start.countDown();

            for (Future<String> future : futures) {
                assertNotNull(future.get(5, TimeUnit.SECONDS));
            }

            assertEquals(3, limiter.getMaxObserved());

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldRejectWhenTimeoutExpires() throws Exception {
        ConcurrencyLimiter limiter = new ConcurrencyLimiter(1);

        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        CountDownLatch entered = new CountDownLatch(1);

        try {
            Future<String> first = executor.submit(() ->
                    limiter.apply(() -> entered.countDown())
            );

            assertTrue(entered.await(2, TimeUnit.SECONDS));

            long start = System.nanoTime();

            assertThrows(
                    RejectedExecutionException.class,
                    () -> limiter.apply(() ->
                            fail("Task must not execute")
                    )
            );

            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(
                    System.nanoTime() - start
            );

            assertTrue(elapsedMs >= 180,
                    "Rejected too early: " + elapsedMs + " ms");

            first.get(5, TimeUnit.SECONDS);

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldReleasePermitAfterException() throws Exception {
        ConcurrencyLimiter limiter = new ConcurrencyLimiter(1);

        assertThrows(
                RuntimeException.class,
                () -> limiter.apply(() -> {
                    throw new RuntimeException("Test exception");
                })
        );

        String result = limiter.apply(() ->
                System.out.println("Second task executed")
        );

        assertNotNull(result);
    }
}
