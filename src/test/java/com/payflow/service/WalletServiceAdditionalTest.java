package com.payflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.payflow.dto.WithdrawRequest;
import com.payflow.entity.WalletEntity;
import com.payflow.exception.InsufficientFundsException;
import com.payflow.repository.UserRepository;
import com.payflow.repository.WalletRepository;
import com.payflow.repository.WalletTransactionRepository;

class WalletServiceAdditionalTest {

    @Test
    void shouldRejectWithdrawalWhenBalanceIsInsufficient() {
        WalletEntity wallet = new WalletEntity();
        wallet.setBalance(new BigDecimal("40.00"));

        WalletRepository walletRepository = mock(WalletRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        WalletTransactionRepository transactionRepository = mock(WalletTransactionRepository.class);
        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));

        WithdrawRequest request = new WithdrawRequest();
        request.setAmount(new BigDecimal("50.00"));
        request.setReference("WTH-INSUFFICIENT-001");

        WalletService service = new WalletService(
                walletRepository, userRepository, transactionRepository);

        assertThrows(InsufficientFundsException.class,
                () -> service.withdraw(1L, request));

        assertEquals(0, wallet.getBalance().compareTo(new BigDecimal("40.00")));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectWithdrawalWhenWalletDoesNotExist() {
        WalletRepository walletRepository = mock(WalletRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        WalletTransactionRepository transactionRepository = mock(WalletTransactionRepository.class);
        when(walletRepository.findById(1L)).thenReturn(Optional.empty());

        WithdrawRequest request = new WithdrawRequest();
        request.setAmount(new BigDecimal("10.00"));
        request.setReference("WTH-NOT-FOUND-001");

        WalletService service = new WalletService(
                walletRepository, userRepository, transactionRepository);

        assertThrows(com.payflow.exception.ResourceNotFoundException.class,
                () -> service.withdraw(1L, request));

        verify(transactionRepository, never()).save(any());
    }
}
