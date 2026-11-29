package ru.yandex.concurrency;

public class Resource {
    public Resource() throws InterruptedException {
        Thread.sleep(3000L);
    }
}
