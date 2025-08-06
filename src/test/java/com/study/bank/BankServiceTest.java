package com.study.bank;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;

public class BankServiceTest {

    private final BankService bankService = new BankService();
    private final String accountNumber = "account01";
    private final String ownerName = "조익현";
    private final long initialBalance = 1000;

    @Before
    public void setUp() {
        bankService.createAccount(accountNumber, ownerName, initialBalance);
    }

    @Test
    public void 정상_계좌_조회() throws AccountNotFoundException {
        // when
        Account account = bankService.getAccount(accountNumber);

        // then
        assertEquals(accountNumber, account.getAccountNumber());
        assertEquals(ownerName, account.getOwnerName());
        assertEquals(initialBalance, account.getBalance());
    }

    @Test
    public void 없는_계좌_조회_시_예외발생() {
        // given
        String invalidAccountNumber = "존재하지 않는 계좌";

        // when & then
        assertThrows(AccountNotFoundException.class,
            () -> bankService.getAccount(invalidAccountNumber));
    }

    @Test
    public void 정상_예금() throws AccountNotFoundException {
        // given
        long amount = 1000;
        String description = "용돈";

        // when
        Transaction transaction = bankService.deposit(accountNumber, amount, description);

        // then
        assertEquals(TransactionType.DEPOSIT, transaction.getType());
        assertEquals(amount, transaction.getAmount());
        assertEquals(description, transaction.getDescription());

        Account account = bankService.getAccount(accountNumber);
        assertEquals(initialBalance + amount, account.getBalance());
    }

    @Test
    public void 음수_예금_시_예외발생() {
        // given
        long amount = -1000;
        String description = "잘못된 입금";

        // when & then
        assertThrows(IllegalArgumentException.class,
            () -> bankService.deposit(accountNumber, amount, description));
    }

    @Test
    public void 영원_예금_시_예외발생() {
        // given
        long amount = 0;
        String description = "0원 입금";

        // when & then
        assertThrows(IllegalArgumentException.class,
            () -> bankService.deposit(accountNumber, amount, description));
    }

    @Test
    public void 정상_출금() throws InsufficientBalanceException, AccountNotFoundException {
        // given
        long amount = 500;
        String description = "껌값";

        // when
        Transaction transaction = bankService.withdraw(accountNumber, amount, description);

        // then
        assertEquals(TransactionType.WITHDRAW, transaction.getType());
        assertEquals(amount, transaction.getAmount());
        assertEquals(description, transaction.getDescription());

        Account account = bankService.getAccount(accountNumber);
        assertEquals(initialBalance - amount, account.getBalance());
    }

    @Test
    public void 출금액이_계좌잔액_초과_시_예외발생() {
        // given
        long amount = 10000;
        String description = "잔액 초과";

        assertThrows(InsufficientBalanceException.class,
            () -> bankService.withdraw(accountNumber, amount, description));
    }

    @Test
    public void 음수_출금_시_예외발생() {
        // given
        long amount = -1000;
        String description = "잘못된 출금";

        // when & then
        assertThrows(IllegalArgumentException.class,
            () -> bankService.withdraw(accountNumber, amount, description));
    }

    @Test
    public void 연속_거래_후_잔액_확인() throws Exception {
        // given
        long deposit1 = 1000;
        long deposit2 = 1200;
        long withdraw1 = 500;
        bankService.deposit(accountNumber, deposit1, "첫 번째 입금");
        bankService.withdraw(accountNumber, withdraw1, "첫 번째 출금");
        bankService.deposit(accountNumber, deposit2, "두 번째 입금");

        // then
        long expectedBalance = initialBalance + deposit1 - withdraw1 + deposit2;
        Account account = bankService.getAccount(accountNumber);
        assertEquals(expectedBalance, account.getBalance());
    }

    @Test
    public void 연속_거래_중_잔액_부족_시_예외발생() throws AccountNotFoundException {
        long deposit1 = 1000;
        long deposit2 = 1200;
        long withdraw1 = 5000;

        bankService.deposit(accountNumber, deposit1, "첫 번째 입금");
        assertThrows(InsufficientBalanceException.class,
            () -> bankService.withdraw(accountNumber, withdraw1, "첫 번째 출금"));
        bankService.deposit(accountNumber, deposit2, "두 번째 입금");

        long expectedBalance = initialBalance + deposit1 + deposit2;
        Account account = bankService.getAccount(accountNumber);
        assertEquals(expectedBalance, account.getBalance());
    }

    @Test
    public void 동시_입금() throws Exception {
        // given
        int threadCount = 10;
        long depositAmount = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        // when
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> bankService.deposit(accountNumber, depositAmount, "동시 입금"));
        }

        executor.shutdown();    // 더 이상 새 작업 받지 않겠다 선언
        executor.awaitTermination(5, TimeUnit.SECONDS);     // 실행 중인 모든 작업 완료할 때까지 최대 5초 대기하겠다

        long expectedBalance = initialBalance + depositAmount * threadCount;
        Account account = bankService.getAccount(accountNumber);
        assertEquals(expectedBalance, account.getBalance());
    }
}