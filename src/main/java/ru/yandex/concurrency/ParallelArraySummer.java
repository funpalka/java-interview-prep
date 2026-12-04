
package ru.yandex.concurrency;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicLong;

public class ParallelArraySummer {

    private final int k;
    private final long[] partialSums;
    private final CyclicBarrier barrier;
    private final AtomicLong total;

    public ParallelArraySummer(int k) {
        if (k <= 0) {
            throw new IllegalArgumentException("Количество частей массива отрицательное");
        }

        this.k = k;
        this.partialSums = new long[k];
        this.total = new AtomicLong();

        this.barrier = new CyclicBarrier(k, () -> {
            long result = 0;

            for (long partial : partialSums) {
                result += partial;
            }

            total.set(result);
            System.out.println("Общая сумма: " + result);
        });
    }

    public synchronized long sum(int[] numbers)
            throws InterruptedException {

        Thread[] threads = new Thread[k];

        for (int i = 0; i < k; i++) {
            final int index = i;

            threads[i] = new Thread(() -> {
                int start = index * numbers.length / k;
                int end = (index + 1) * numbers.length / k;

                long partial = 0;

                for (int j = start; j < end; j++) {
                    partial += numbers[j];
                }

                partialSums[index] = partial;

                System.out.printf(
                        "%s: частичная сумма = %d%n",
                        Thread.currentThread().getName(),
                        partial
                );

                try {
                    barrier.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (BrokenBarrierException e) {
                    throw new IllegalStateException(
                            "Barrier is broken", e
                    );
                }

            }, "Worker-" + index);

            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        return total.get();
    }
}
