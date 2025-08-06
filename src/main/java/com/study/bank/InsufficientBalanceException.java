package com.study.bank;

public class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
    
    public InsufficientBalanceException(String accountNumber, long requestedAmount, long currentBalance) {
        super(String.format("계좌 %s에서 %d원 출금 요청했으나 잔액이 %d원입니다.", 
                           accountNumber, requestedAmount, currentBalance));
    }
}