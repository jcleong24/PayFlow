package com.payflow.service;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.payflow.model.Wallet;
import com.payflow.repository.UserRepository;
import com.payflow.repository.WalletRepository;
import com.payflow.repository.WalletTransactionRepository;

public class WalletServiceMockitoTest {

        @Test // Trigger and verify failure
        public void shouldRollbackWhenDestinationDepositFails() {

                Wallet walletA = mock(Wallet.class);
                Wallet walletB = mock(Wallet.class);

                when(walletA.getBalance()).thenReturn(new BigDecimal("500.00"));

                doThrow(
                                new IllegalArgumentException("Deposit failed"))
                                .when(walletB).deposit(any(BigDecimal.class));

                WalletRepository walletRepository = mock(WalletRepository.class);
                UserRepository userRepository = mock(UserRepository.class);
                WalletTransactionRepository walletTransactionRepository = mock(WalletTransactionRepository.class);

                WalletService service = new WalletService(walletRepository, userRepository,
                                walletTransactionRepository);

                assertThrows(IllegalArgumentException.class,
                                () -> service.transfer(walletA, walletB, new BigDecimal("100.00")));

                verify(walletA).withdraw(eq(new BigDecimal("100.00")));
                verify(walletB).deposit(eq(new BigDecimal("100.00")));

                // verify Wallet's A rollback
                verify(walletA).deposit(eq(new BigDecimal("100.00")));
        }

        @Test // handles double failure scenario
        public void shouldPreserveOriginalExceptionWhenRollbackFails() {
                Wallet walletA = mock(Wallet.class);
                Wallet walletB = mock(Wallet.class);

                when(walletA.getBalance()).thenReturn(new BigDecimal("500.00"));

                doThrow(
                                new IllegalArgumentException("Rollback failed"))
                                .when(walletA).deposit(any(BigDecimal.class));

                doThrow(
                                new IllegalArgumentException("Destination Deposit failed"))
                                .when(walletB).deposit(any(BigDecimal.class));

                WalletRepository walletRepository = mock(WalletRepository.class);
                UserRepository userRepository = mock(UserRepository.class);
                WalletTransactionRepository walletTransactionRepository = mock(WalletTransactionRepository.class);

                WalletService service = new WalletService(walletRepository, userRepository,
                                walletTransactionRepository);

                IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                () -> service.transfer(walletA, walletB, new BigDecimal("100.00")));

                verify(walletA).withdraw(eq(new BigDecimal("100.00")));
                verify(walletB).deposit(eq(new BigDecimal("100.00")));

                // verify Wallet's A rollback
                verify(walletA).deposit(eq(new BigDecimal("100.00")));

                assertEquals("Destination Deposit failed", exception.getMessage());

                assertEquals(1, exception.getSuppressed().length);

                assertEquals("Rollback failed", exception.getSuppressed()[0].getMessage());
        }

        @Test // Verify transfer amount is zero of negative
        public void shouldNotTransferWhenAmountIsInvalid() {
                Wallet walletA = mock(Wallet.class);
                Wallet walletB = mock(Wallet.class);

                WalletRepository walletRepository = mock(WalletRepository.class);
                UserRepository userRepository = mock(UserRepository.class);
                WalletTransactionRepository walletTransactionRepository = mock(WalletTransactionRepository.class);

                WalletService service = new WalletService(walletRepository, userRepository,
                                walletTransactionRepository);

                IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                () -> service.transfer(walletA, walletB, new BigDecimal("-100.00")));

                verify(walletA, never()).withdraw(any(BigDecimal.class));
                verify(walletB, never()).deposit(any(BigDecimal.class));

                assertEquals("Transfer amount must be greater than zero.", exception.getMessage());

                assertEquals(0, exception.getSuppressed().length);
        }
}
