package com.payflow.service;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import com.payflow.model.Wallet;
import com.payflow.repository.UserRepository;
import com.payflow.repository.WalletRepository;
import com.payflow.repository.WalletTransactionRepository;

public class WalletServiceTest {

    @Test
    public void shouldTransferAmountBetweenTwoWallets() {

        Wallet walletA = new Wallet(123456L, "WalletA");
        walletA.deposit(new BigDecimal("500.00"));

        Wallet walletB = new Wallet(234567L, "WalletB");
        walletB.deposit(new BigDecimal("200.00"));

        WalletRepository walletRepository = mock(WalletRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        WalletTransactionRepository walletTransactionRepository = mock(WalletTransactionRepository.class);

        WalletService service = new WalletService(walletRepository, userRepository, walletTransactionRepository);

        service.transfer(walletA, walletB, new BigDecimal("100.00"));

        assertEquals(new BigDecimal("400.00"), walletA.getBalance());
        assertEquals(new BigDecimal("300.00"), walletB.getBalance());
    }

    @Test // Test insufficient balancce
    public void shouldRejectInsufficientBalance() {
        Wallet walletA = new Wallet(223456L, "WalletA");
        walletA.deposit(new BigDecimal("100.00"));

        Wallet walletB = new Wallet(323456L, "WalletB");
        walletB.deposit(new BigDecimal("200.00"));

        WalletRepository walletRepository = mock(WalletRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        WalletTransactionRepository walletTransactionRepository = mock(WalletTransactionRepository.class);

        WalletService service = new WalletService(walletRepository, userRepository, walletTransactionRepository);

        assertThrows(IllegalArgumentException.class,
                () -> service.transfer(walletA, walletB, new BigDecimal("150.00")));

        assertEquals(new BigDecimal("100.00"), walletA.getBalance());
        assertEquals(new BigDecimal("200.00"), walletB.getBalance());
    }

    @Test // Test atomicity problem
    public void shouldRejectIfWalletIsAtomic() {
        Wallet walletA = spy(new Wallet(123456L, "WalletA"));
        walletA.deposit(new BigDecimal("500.00"));

        Wallet walletB = spy(new Wallet(234567L, "WalletB"));
        walletB.deposit(new BigDecimal("200.00"));

        // Configure Wallet B's deposit() to throw IllegalArgumentException.
        doThrow(
                new IllegalArgumentException("Deposit failed"))
                .when(walletB).deposit(new BigDecimal("150.00"));

        WalletRepository walletRepository = mock(WalletRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        WalletTransactionRepository walletTransactionRepository = mock(WalletTransactionRepository.class);

        WalletService service = new WalletService(walletRepository, userRepository, walletTransactionRepository);

        assertEquals(new BigDecimal("500.00"), walletA.getBalance());
        assertEquals(new BigDecimal("200.00"), walletB.getBalance());

        assertThrows(IllegalArgumentException.class,
                () -> service.transfer(walletA, walletB, new BigDecimal("150.00")));

        verify(walletA).withdraw(eq(new BigDecimal("150.00")));
        verify(walletB).deposit(eq(new BigDecimal("150.00")));

        // verify Wallet's A rollback
        verify(walletA).deposit(eq(new BigDecimal("150.00")));

        assertEquals(new BigDecimal("500.00"), walletA.getBalance());
        assertEquals(new BigDecimal("200.00"), walletB.getBalance());

    }
}
