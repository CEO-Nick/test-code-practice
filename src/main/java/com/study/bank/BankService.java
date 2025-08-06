package com.study.bank;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class BankService {
    private final Map<String, Account> accounts;
    private final List<Transaction> transactionHistory;
    private final AtomicLong transactionCounter;

    public BankService() {
        this.accounts = new ConcurrentHashMap<>();
        this.transactionHistory = Collections.synchronizedList(new ArrayList<>());
        this.transactionCounter = new AtomicLong(1);
    }

    public Account createAccount(String accountNumber, String ownerName, long initialBalance) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("계좌번호는 필수입니다.");
        }
        if (ownerName == null || ownerName.trim().isEmpty()) {
            throw new IllegalArgumentException("계좌 소유자명은 필수입니다.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("초기 잔액은 0 이상이어야 합니다.");
        }
        if (accounts.containsKey(accountNumber)) {
            throw new IllegalArgumentException("이미 존재하는 계좌번호입니다: " + accountNumber);
        }

        Account account = new Account(accountNumber, ownerName, initialBalance);
        accounts.put(accountNumber, account);
        return account;
    }

    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw AccountNotFoundException.forAccountNumber(accountNumber);
        }
        return account;
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    public Transaction deposit(String accountNumber, long amount, String description) 
            throws AccountNotFoundException {
        Account account = getAccount(accountNumber);
        account.deposit(amount);
        
        Transaction transaction = new Transaction(
                generateTransactionId(),
                TransactionType.DEPOSIT,
                null,
                accountNumber,
                amount,
                description
        );
        transactionHistory.add(transaction);
        return transaction;
    }

    public Transaction withdraw(String accountNumber, long amount, String description) 
            throws AccountNotFoundException, InsufficientBalanceException {
        Account account = getAccount(accountNumber);
        
        if (!account.withdraw(amount)) {
            throw new InsufficientBalanceException(accountNumber, amount, account.getBalance());
        }
        
        Transaction transaction = new Transaction(
                generateTransactionId(),
                TransactionType.WITHDRAW,
                accountNumber,
                null,
                amount,
                description
        );
        transactionHistory.add(transaction);
        return transaction;
    }

    public Transaction transfer(String fromAccountNumber, String toAccountNumber, 
                              long amount, String description) 
            throws AccountNotFoundException, InsufficientBalanceException {
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("같은 계좌로는 이체할 수 없습니다.");
        }

        Account fromAccount = getAccount(fromAccountNumber);
        Account toAccount = getAccount(toAccountNumber);

        synchronized (this) {
            if (!fromAccount.withdraw(amount)) {
                throw new InsufficientBalanceException(fromAccountNumber, amount, fromAccount.getBalance());
            }
            toAccount.deposit(amount);
        }

        Transaction transaction = new Transaction(
                generateTransactionId(),
                TransactionType.TRANSFER,
                fromAccountNumber,
                toAccountNumber,
                amount,
                description
        );
        transactionHistory.add(transaction);
        return transaction;
    }

    public List<Transaction> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }

    public List<Transaction> getTransactionHistory(String accountNumber) {
        List<Transaction> accountTransactions = new ArrayList<>();
        for (Transaction transaction : transactionHistory) {
            if (accountNumber.equals(transaction.getFromAccount()) || 
                accountNumber.equals(transaction.getToAccount())) {
                accountTransactions.add(transaction);
            }
        }
        return accountTransactions;
    }

    public boolean accountExists(String accountNumber) {
        return accounts.containsKey(accountNumber);
    }

    public int getTotalAccountCount() {
        return accounts.size();
    }

    public long getTotalBalance() {
        return accounts.values().stream()
                .mapToLong(Account::getBalance)
                .sum();
    }

    private String generateTransactionId() {
        return "TXN" + String.format("%08d", transactionCounter.getAndIncrement());
    }
}