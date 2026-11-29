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

class BankTransferServiceTest {

    @Test
    void shouldTransferBetweenAccounts () {
        Account first = new Account(0, 1000);
        Account firstAfterTransaction = new Account(0, 0);

        Account second = new Account(1, 500);
        Account secondAfterTransaction = new Account(1, 1500);

        BankTransferService service = new BankTransferService();

        service.transfer(first, second, 1000);

        assertEquals(first, firstAfterTransaction);
        assertEquals(second, secondAfterTransaction);
    }



    @Test
    void shouldNotDeadlock() throws Exception {

        int threadsCount = 10;
        BankTransferService service = new BankTransferService();

        Account first = new Account(0, 500000);
        Account second = new Account(1, 500000);

        ExecutorService executor =
                Executors.newFixedThreadPool(threadsCount);

        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < threadsCount; i++) {
                final int t = i;

                futures.add(executor.submit(() -> {
                    try {
                        start.await();
                        for (int j = 0; j < 10000; j++) {
                            if (t % 2 == 0) {
                                service.transfer(first, second, 1);
                            } else {
                                service.transfer(second, first, 2);
                            }
                        }
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    return;
                }));
            }

            start.countDown();

            for (Future<?> future : futures) {
                future.get(10, TimeUnit.SECONDS);
            }

        } finally {
            executor.shutdownNow();
        }

        assertEquals(550000, first.getBalance());
        assertEquals(450000, second.getBalance());
    }
}


