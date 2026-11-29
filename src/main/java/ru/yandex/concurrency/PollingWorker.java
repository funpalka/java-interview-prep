package ru.yandex.concurrency;

public class PollingWorker {

    private volatile boolean running;
    private boolean started;

    private final Thread thread = new Thread(() -> {
        int tic = 0;
        while (running) {
            System.out.println(tic);
            tic++;
            try {
                Thread.sleep(100L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    });

    public synchronized void start() {
        if (!started) {
            running = true;
            started = true;
            thread.start();
        }
    }

    public void stop() throws InterruptedException {
        synchronized (this) {
            if (running) {
                running = false;
                thread.interrupt();
            }
        }
        thread.join();
    }

    public boolean isAlive() {
        return thread.isAlive();
    }
}