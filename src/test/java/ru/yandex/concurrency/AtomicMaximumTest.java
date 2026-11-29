package ru.yandex.concurrency;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class AtomicMaximumTest {

    @Test
    void shouldWorkWithMultipleThreads() throws Exception {
        AtomicMaximum maximum = new AtomicMaximum();

        int threadCount = 10;
        int valuesPerThread = 1000;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        try {
            for (int t = 0; t < threadCount; t++) {
                final int threadIndex = t;

                futures.add(executor.submit(() -> {
                    System.out.println(Thread.currentThread().getName() + " - на старте");
                    start.await();
                    System.out.println(Thread.currentThread().getName() + " - начал работу");
                    for (int i = 0; i < valuesPerThread; i++) {
                        long value = threadIndex * 1000L + i;
                        maximum.submit(value);

                        if (i == 999) {
                            System.out.println(value);
                        }
                    }

                    // у задачи нет результата
                    return null;
                }));
            }

            start.countDown();

            // ждём выполение всех задач
            for (Future<?> future : futures) {
                future.get(10, TimeUnit.SECONDS);
            }

            assertEquals(9999L, maximum.getMax());

        } finally {
            executor.shutdownNow();
        }
    }

}