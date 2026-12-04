package ru.yandex.concurrency;

import java.util.concurrent.atomic.AtomicLong;

public class AtomicMaximum {

    private final AtomicLong atomicLong = new AtomicLong(Long.MIN_VALUE);

    public void submit(long value) {
        //atomicLong.updateAndGet(current -> Math.max(current, value));

        boolean flag = false;
        while (!flag) {
            long currentValue = atomicLong.get();
            if (currentValue < value) {
                //Thread.sleep(2L);
                boolean success = atomicLong.compareAndSet(currentValue, value);
                //if (!success) {
                //    System.out.println("Compare вернул false, повтор цикла");
                //}
                flag = success;
            } else {
                flag = true;
            }
        }
    }

    public long getMax() {
    return atomicLong.get();
    }
}