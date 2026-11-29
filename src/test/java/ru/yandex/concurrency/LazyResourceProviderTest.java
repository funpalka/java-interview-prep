package ru.yandex.concurrency;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;

class LazyResourceProviderTest {

    @Test
    void shouldReturnSameResourceOnRepeatedCalls() throws InterruptedException {
        LazyResourceProvider provider = new LazyResourceProvider();

        Resource resource1 = provider.getResource();
        Resource resource2 = provider.getResource();

        assertSame(resource1, resource2);
    }

    @Test
    void shouldReturnSameResourceFromMultipleThreads() throws InterruptedException, ExecutionException, TimeoutException {
        LazyResourceProvider provider = new LazyResourceProvider();

        int threadsCount = 20;
        ExecutorService executorService = Executors.newFixedThreadPool(threadsCount);

        CountDownLatch countDownLatch = new CountDownLatch(1);

        List<Future<Resource>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < threadsCount; i++) {

                futures.add(executorService.submit(() -> {
                    countDownLatch.await();
                    return provider.getResource();
                }));
            }
            countDownLatch.countDown();

            Resource resource = futures.get(0).get(10, TimeUnit.SECONDS);

            for (Future<Resource> future : futures) {
                assertSame(future.get(10, TimeUnit.SECONDS), resource);
            }
        } finally {
            executorService.shutdown();
        }
    }
}