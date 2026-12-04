
package ru.yandex.concurrency;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class LockFreeStackTest {

    @Test
    void shouldFollowLifoOrder() {
        LockFreeStack<Integer> stack = new LockFreeStack<>();

        stack.push(10);
        stack.push(20);
        stack.push(30);

        assertEquals(30, stack.pop().orElseThrow());
        assertEquals(20, stack.pop().orElseThrow());
        assertEquals(10, stack.pop().orElseThrow());
        assertTrue(stack.pop().isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenStackIsEmpty() {
        LockFreeStack<String> stack = new LockFreeStack<>();

        assertTrue(stack.pop().isEmpty());
    }

    @Test
    void shouldHandleConcurrentPushes() throws Exception {
        LockFreeStack<Integer> stack = new LockFreeStack<>();

        int threadCount = 10;
        int valuesPerThread = 1000;

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        try {
            for (int t = 0; t < threadCount; t++) {
                final int threadIndex = t;

                futures.add(executor.submit(() -> {
                    start.await();

                    for (int i = 0; i < valuesPerThread; i++) {
                        stack.push(threadIndex * 1000 + i);
                    }

                    return null;
                }));
            }

            start.countDown();

            for (Future<?> future : futures) {
                future.get(10, TimeUnit.SECONDS);
            }

            Set<Integer> values = new HashSet<>();

            for (int i = 0; i < 10_000; i++) {
                Integer value = stack.pop().orElseThrow();

                assertTrue(values.add(value),
                        "Duplicate value: " + value);
            }

            assertEquals(10_000, values.size());
            assertTrue(stack.pop().isEmpty());

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldHandleConcurrentPops() throws Exception {
        LockFreeStack<Integer> stack = new LockFreeStack<>();

        int threadCount = 10;
        int totalValues = 10_000;

        for (int i = 0; i < totalValues; i++) {
            stack.push(i);
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        CountDownLatch start = new CountDownLatch(1);

        try {
            List<Future<Set<Integer>>> futures = new ArrayList<>();

            for (int t = 0; t < threadCount; t++) {
                futures.add(executor.submit(() -> {
                    start.await();

                    Set<Integer> localValues = new HashSet<>();

                    while (true) {
                        var value = stack.pop();

                        if (value.isEmpty()) {
                            break;
                        }

                        localValues.add(value.get());
                    }

                    return localValues;
                }));
            }

            start.countDown();

            Set<Integer> allValues = new HashSet<>();
            int poppedCount = 0;

            for (Future<Set<Integer>> future : futures) {
                Set<Integer> localValues =
                        future.get(10, TimeUnit.SECONDS);

                poppedCount += localValues.size();

                for (Integer value : localValues) {
                    assertTrue(allValues.add(value),
                            "Duplicate value: " + value);
                }
            }

            assertEquals(totalValues, poppedCount);
            assertEquals(totalValues, allValues.size());
            assertTrue(stack.pop().isEmpty());

        } finally {
            executor.shutdownNow();
        }
    }
}
