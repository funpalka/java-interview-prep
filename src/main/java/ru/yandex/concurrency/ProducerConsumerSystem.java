package ru.yandex.concurrency;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class ProducerConsumerSystem {

    private final BlockingQueue<String> tasksQueue = new ArrayBlockingQueue<>(10);

    private static final String POISON_PILL = "POISON_PILL";

    public static final int CONSUMER_CONCURRENCY = 3;
    public static final int PRODUCER_CONCURRENCY = 2;

    private final AtomicInteger tasksCompleted = new AtomicInteger();

    public int getTasksCompleted() {
        return tasksCompleted.get();
    }


    public void produce(String task) throws InterruptedException {
        if (POISON_PILL.equals(task)) {
            throw new IllegalArgumentException("Передан POISON_PILL");
        }
        if (task == null) {
            throw new IllegalArgumentException("Передан null, не поддерживается очередью");
        }
        tasksQueue.put(task);
    }


    public void consume() throws InterruptedException {
        while (true) {
            String take = tasksQueue.take();
            if (POISON_PILL.equals(take)) {
                break;
            }
            System.out.println(Thread.currentThread().getName() + " processed " + take);
            tasksCompleted.incrementAndGet();
        }
    }

    public void stopConsumers() throws InterruptedException {
        for (int i = 0; i < CONSUMER_CONCURRENCY; i++) {
            tasksQueue.put(POISON_PILL);
        }
    }
}
