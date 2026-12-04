
package ru.yandex.concurrency;

import java.time.LocalDateTime;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyLimiter {

    //счётчики для проверки количества потоков в методе
    private final AtomicInteger active = new AtomicInteger();
    private final AtomicInteger maxObserved = new AtomicInteger();

    private final Semaphore available;

    public ConcurrencyLimiter(int maxConcurrentCalls) {
        if (maxConcurrentCalls <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }
        this.available = new Semaphore(maxConcurrentCalls);
    }

    public String apply(Runnable task) throws InterruptedException {

        boolean acquired = available.tryAcquire(200, TimeUnit.MILLISECONDS);

        if (!acquired) {
            throw new RejectedExecutionException("Не удалось получить разрешение в течение 200 мс");
        }

        try {
            int current = active.incrementAndGet();
            maxObserved.accumulateAndGet(current, Math::max);
            System.out.println(LocalDateTime.now() + " " + Thread.currentThread() + " - начал работу");
            task.run();
            Thread.sleep(2000);
            System.out.println(LocalDateTime.now() + " " + Thread.currentThread() + " - закончил работу");
            return Thread.currentThread().getName();
        } finally {
            active.decrementAndGet();
            available.release();
        }
    }

    public int getMaxObserved() {
        return maxObserved.get();
    }
}