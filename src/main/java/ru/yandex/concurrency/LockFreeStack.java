
package ru.yandex.concurrency;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public class LockFreeStack<T> {

    private static class Node<T> {
        final T value;
        Node<T> next;

        Node(T value) {
            this.value = value;
        }
    }

    private final AtomicReference<Node<T>> head =
            new AtomicReference<>();

    public void push(T value) {
        Objects.requireNonNull(value, "Value must not be null");

        Node<T> newNode = new Node<>(value);

        while (true) {
            Node<T> currentHead = head.get();

            newNode.next = currentHead;

            if (head.compareAndSet(currentHead, newNode)) {
                return;
            }
        }
    }

    public Optional<T> pop() {
        while (true) {
            Node<T> currentHead = head.get();

            if (currentHead == null) {
                return Optional.empty();
            }

            Node<T> next = currentHead.next;

            if (head.compareAndSet(currentHead, next)) {
                return Optional.of(currentHead.value);
            }
        }
    }
}
