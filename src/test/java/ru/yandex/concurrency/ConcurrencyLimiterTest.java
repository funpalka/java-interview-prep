
package ru.yandex.concurrency;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrencyLimiterTest {

    @Test
    void shouldNotExceedMaxConcurrentCalls() throws Exception {
        int maxConcurrentCalls = 3;
        int threadsCount = 10;

        ConcurrencyLimiter limiter =
                new ConcurrencyLimiter(maxConcurrentCalls);

        ExecutorService executor =
                Executors.newFixedThreadPool(threadsCount);

        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < threadsCount; i++) {
                futures.add(executor.submit(() -> {
                    start.await();

                    return limiter.apply(() -> {

                    });
                }));
            }

            start.countDown();

            for (Future<String> future : futures) {
                future.get(20, TimeUnit.SECONDS);
            }

            assertTrue(limiter.getMaxObserved() <= maxConcurrentCalls);
            assertEquals(maxConcurrentCalls, limiter.getMaxObserved());

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldReleasePermitAfterException() throws Exception {
        ConcurrencyLimiter limiter = new ConcurrencyLimiter(1);

        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        try {
            assertThrows(
                    RuntimeException.class,
                    () -> limiter.apply(() -> {
                        throw new RuntimeException("Test exception");
                    })
            );
            Future<String> future = executor.submit(() ->
                    limiter.apply(() ->
                            System.out.println("Second task executed")
                    )
            );
            assertNotNull(future.get(5, TimeUnit.SECONDS));

        } finally {
            executor.shutdownNow();
        }
    }
}
