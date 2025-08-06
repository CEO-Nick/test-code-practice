package com.study.bank;

public class AccountNotFoundException extends Exception {
    public AccountNotFoundException(String message) {
        super(message);
    }
    
    public static AccountNotFoundException forAccountNumber(String accountNumber) {
        return new AccountNotFoundException(String.format("계좌번호 '%s'를 찾을 수 없습니다.", accountNumber));
    }
}