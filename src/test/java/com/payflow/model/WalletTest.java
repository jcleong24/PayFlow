package com.payflow.model;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

// Unit test responsibility, check:
// - when null data is created in object
// - when negative amount is entered
// - when null is entered
// - when zero amount is entered

public class WalletTest {

    @Test
    void shouldReturnZeroWhenWalletIsCreated() {

        Wallet wallet = new Wallet(123456L, "John");

        assertEquals(BigDecimal.ZERO, wallet.getBalance());
    }

    @Test // Throws when Wallet ID is NULL
    void shouldThrowExceptionWhenWalletIdIsNull() {
        assertThrows(
                IllegalArgumentException.class, () -> new Wallet(null, "John"));
    }

    @Test // Reject blank owner name
    void shouldRejectBlankOwnerName() {
        assertThrows(
                IllegalArgumentException.class, () -> new Wallet(123456L, "   "));
    }

    // ================ Deposit unit tests ========================
    @Test // Deposit successful
    void shouldIncreaseBalanceWhenDepositIsSuccessful() {
        Wallet wallet = new Wallet(123456L, "John");

        wallet.deposit(new BigDecimal("100.00"));

        assertEquals(new BigDecimal("100.00"), wallet.getBalance());
    }

    @Test // Reject negative deposit
    void shouldThrowExceptionWhenDepositIsNegative() {
        Wallet wallet = new Wallet(234567L, "Wick");
        assertThrows(
                IllegalArgumentException.class, () -> wallet.deposit(new BigDecimal("-100.00")));

        assertEquals(BigDecimal.ZERO, wallet.getBalance()); // should remain ZERO as deposit is unsuccessful
    }

    @Test // Zero deposit
    void shouldThrowExceptionWhenDepositIsZero() {
        Wallet wallet = new Wallet(345678L, "Doe");
        assertThrows(
                IllegalArgumentException.class, () -> wallet.deposit(BigDecimal.ZERO));

        assertEquals(BigDecimal.ZERO, wallet.getBalance()); // should remain ZERO as deposit is unsuccessful
    }

    @Test // Null deposit
    void shouldThrowExceptionWhenDepositIsNull() {
        Wallet wallet = new Wallet(456789L, "Johnny");
        assertThrows(
                IllegalArgumentException.class, () -> wallet.deposit(null));

        assertEquals(BigDecimal.ZERO, wallet.getBalance()); // should remain ZERO as deposit is unsuccessful
    }

    // ================ Withdrawal unit test ===================
    @Test // Withdrawal successful
    void shouldDecreaseBalanceWhenWithdrawalIsSuccessful() {
        Wallet wallet = new Wallet(12345L, "Jimmy");

        wallet.deposit(new BigDecimal("200.00"));
        wallet.withdraw(new BigDecimal("50.00"));
        assertEquals(new BigDecimal("150.00"), wallet.getBalance()); // check final balance is RM150.00
    }

    @Test // Reject insufficient balance
    void shouldThrowExceptionWhenWithdrawalExceedsBalance() {
        Wallet wallet = new Wallet(22345L, "Kimmy");

        wallet.deposit(new BigDecimal("100.00"));
        assertThrows(
                IllegalArgumentException.class, () -> wallet.withdraw(new BigDecimal("150.00")));

        assertEquals(new BigDecimal("100.00"), wallet.getBalance());
    }

    @Test // negative withdrawal
    void shouldThrowExceptionWhenWithdrawalIsNegative() {
        Wallet wallet = new Wallet(1234567L, "Timmy");
        wallet.deposit(new BigDecimal("100.00"));

        assertThrows(
                IllegalArgumentException.class, () -> wallet.withdraw(new BigDecimal("-50.00")));

        assertEquals(new BigDecimal("100.00"), wallet.getBalance());
    }

    @Test // zero withdrawal
    void shouldThrowExceptionWhenWithdrawalIsZero() {
        Wallet wallet = new Wallet(234568L, "Gimmy");
        wallet.deposit(new BigDecimal("100.00"));
        assertThrows(
                IllegalArgumentException.class, () -> wallet.withdraw(new BigDecimal("0.00")));
        assertEquals(new BigDecimal("100.00"), wallet.getBalance());
    }

    @Test // null withdrawal
    void shouldThrowExceptionWhenWithdrawalIsNull() {
        Wallet wallet = new Wallet(23456890L, "Rimey");
        wallet.deposit(new BigDecimal("100.00"));
        assertThrows(
                IllegalArgumentException.class, () -> wallet.withdraw(null));
        assertEquals(new BigDecimal("100.00"), wallet.getBalance());
    }

    @Test // Additional test for multiple transaction
    void shouldMaintainCorrectBalanceAfterMultipleTransactions() {
        Wallet wallet = new Wallet(3345678L, "Molly");
        wallet.deposit(new BigDecimal("500.00"));
        wallet.deposit(new BigDecimal("200.00"));
        wallet.withdraw(new BigDecimal("150.00"));
        wallet.withdraw(new BigDecimal("100.00"));

        assertEquals(new BigDecimal("450.00"), wallet.getBalance());
    }
}
