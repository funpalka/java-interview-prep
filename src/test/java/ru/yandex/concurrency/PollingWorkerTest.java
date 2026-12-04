package ru.yandex.concurrency;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PollingWorkerTest {

    @Test
    void shouldStopWorkerGracefully() throws InterruptedException {

        PollingWorker worker = new PollingWorker();
        worker.start();
        Thread.sleep(300L);
        worker.stop();
        assertFalse(worker.isAlive());

        worker.start();
        assertFalse(worker.isAlive());
    }

}