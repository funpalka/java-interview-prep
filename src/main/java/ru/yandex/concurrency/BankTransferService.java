package ru.yandex.concurrency;

public class BankTransferService {

    public void transfer(Account from, Account to, long amount) {
        if (amount <= 0) {
            throw new RuntimeException("Некорректная сумма");
        }
        if (from.equals(to)) {
            throw new RuntimeException("Перевод на тот же счёт");
        }

        Account first = from.getId() < to.getId() ? from : to;
        Account second = from.getId() > to.getId() ? from : to;
        synchronized (first) {
            synchronized (second) {
                if (from.getBalance() >= amount) {
                    from.setBalance(from.getBalance() - amount);
                    to.setBalance(to.getBalance() + amount);
                } else {
                    throw new RuntimeException("Недостаточно средств");
                }
            }
        }
    }
}