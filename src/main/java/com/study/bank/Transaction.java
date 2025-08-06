package com.study.bank;

import java.time.LocalDateTime;

public class Transaction {
    private final String transactionId;
    private final TransactionType type;
    private final String fromAccount;
    private final String toAccount;
    private final long amount;
    private final LocalDateTime timestamp;
    private final String description;

    public Transaction(String transactionId, TransactionType type, String fromAccount, 
                      String toAccount, long amount, String description) {
        this.transactionId = transactionId;
        this.type = type;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.description = description;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public TransactionType getType() {
        return type;
    }

    public String getFromAccount() {
        return fromAccount;
    }

    public String getToAccount() {
        return toAccount;
    }

    public long getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return String.format("Transaction{id='%s', type=%s, from='%s', to='%s', amount=%d, timestamp=%s, description='%s'}",
                transactionId, type, fromAccount, toAccount, amount, timestamp, description);
    }
}