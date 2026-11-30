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

class ProducerConsumerSystemTest {

    @Test
    void shouldProcessAllTasksAndStopConsumers() throws InterruptedException, ExecutionException, TimeoutException {
        ProducerConsumerSystem system = new ProducerConsumerSystem();

        ExecutorService executor = Executors.newFixedThreadPool(5);

        CountDownLatch start = new CountDownLatch(1);

        List<Future<?>> producerFutures = new ArrayList<>();
        List<Future<?>> consumerFutures = new ArrayList<>();

        try {
            for (int i = 0; i < ProducerConsumerSystem.PRODUCER_CONCURRENCY; i++) {
                final int prefix = i;

                producerFutures.add(executor.submit(() -> {
                    try {
                        start.await();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    for (int j = 0; j < 10; j++) {
                        try {
                            system.produce("Task "+ prefix + " " + j);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }

                }));
            }

            for (int i = 0; i < ProducerConsumerSystem.CONSUMER_CONCURRENCY; i++) {
                consumerFutures.add(executor.submit(() -> {
                    try {
                        start.await();
                        system.consume();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }));
            }

            start.countDown();

            for (Future<?> future : producerFutures) {
                future.get(10, TimeUnit.SECONDS);
            }
            system.stopConsumers();

            for (Future<?> future : consumerFutures) {
                future.get(10, TimeUnit.SECONDS);
            }

            assertEquals(20, system.getTasksCompleted());

        } finally {
            executor.shutdown();
        }
    }

}