package com.study.bank;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;

public class Account {
    private final String accountNumber;
    private final String ownerName;
    private final AtomicLong balance;
    private final LocalDateTime createdAt;

    public Account(String accountNumber, String ownerName, long initialBalance) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = new AtomicLong(initialBalance);
        this.createdAt = LocalDateTime.now();
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public long getBalance() {
        return balance.get();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    synchronized boolean withdraw(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("출금액은 0보다 커야 합니다.");
        }
        
        long currentBalance = balance.get();
        if (currentBalance >= amount) {
            balance.addAndGet(-amount);
            return true;
        }
        return false;
    }

    synchronized void deposit(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("입금액은 0보다 커야 합니다.");
        }
        balance.addAndGet(amount);
    }

    @Override
    public String toString() {
        return String.format("Account{accountNumber='%s', ownerName='%s', balance=%d, createdAt=%s}",
                accountNumber, ownerName, balance.get(), createdAt);
    }
}