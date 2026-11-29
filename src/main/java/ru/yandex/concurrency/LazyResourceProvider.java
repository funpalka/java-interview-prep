package ru.yandex.concurrency;

public class LazyResourceProvider {

    private volatile Resource resource;

    public Resource getResource() throws InterruptedException {

        if (resource == null) {
            synchronized (this) {
                if (resource == null) {
                    this.resource = new Resource();
                }
            }
        }
        return resource;
    }
}