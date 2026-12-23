package com.payflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.payflow.dto.TransferRequest;
import com.payflow.entity.WalletEntity;
import com.payflow.entity.WalletTransactionEntity;
import com.payflow.exception.DuplicateReferenceException;
import com.payflow.exception.InsufficientFundsException;
import com.payflow.exception.ResourceNotFoundException;
import com.payflow.repository.WalletRepository;
import com.payflow.repository.WalletTransactionRepository;

class TransferServiceTest {

    private WalletRepository walletRepository;
    private WalletTransactionRepository transactionRepository;
    private TransferService transferService;

    @BeforeEach
    void setUp() {
        walletRepository = org.mockito.Mockito.mock(WalletRepository.class);
        transactionRepository = org.mockito.Mockito.mock(WalletTransactionRepository.class);
        transferService = new TransferService(walletRepository, transactionRepository);
        when(transactionRepository.existsByReference("TRF-001")).thenReturn(false);
    }

    @Test
    void shouldTransferSuccessfullyAndSaveTransaction() {
        WalletEntity sender = wallet(1L, "500.00");
        WalletEntity receiver = wallet(2L, "100.00");

        when(walletRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(walletRepository.findById(2L)).thenReturn(Optional.of(receiver));

        transferService.transfer(1L, request(2L, "50.00", "TRF-001"));

        assertEquals(0, sender.getBalance().compareTo(new BigDecimal("450.00")));
        assertEquals(0, receiver.getBalance().compareTo(new BigDecimal("150.00")));

        ArgumentCaptor<WalletTransactionEntity> captor =
                ArgumentCaptor.forClass(WalletTransactionEntity.class);
        verify(transactionRepository).save(captor.capture());

        WalletTransactionEntity saved = captor.getValue();
        assertEquals(sender, saved.getSenderWallet());
        assertEquals(receiver, saved.getReceiverWallet());
        assertEquals(0, saved.getAmount().compareTo(new BigDecimal("50.00")));
        assertEquals("TRANSFER", saved.getType());
        assertEquals("SUCCESS", saved.getStatus());
        assertEquals("TRF-001", saved.getReference());
    }

    @Test
    void shouldRejectDuplicateReference() {
        when(transactionRepository.existsByReference("TRF-001")).thenReturn(true);

        assertThrows(DuplicateReferenceException.class,
                () -> transferService.transfer(1L, request(2L, "50.00", "TRF-001")));

        verify(walletRepository, never()).findById(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenSenderWalletDoesNotExist() {
        when(walletRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transferService.transfer(1L, request(2L, "50.00", "TRF-001")));

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenReceiverWalletDoesNotExist() {
        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet(1L, "500.00")));
        when(walletRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transferService.transfer(1L, request(2L, "50.00", "TRF-001")));

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectTransferToSameWallet() {
        WalletEntity sameWallet = wallet(1L, "500.00");
        when(walletRepository.findById(1L)).thenReturn(Optional.of(sameWallet));

        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(1L, request(1L, "50.00", "TRF-001")));

        assertEquals(0, sameWallet.getBalance().compareTo(new BigDecimal("500.00")));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectTransferWhenSenderHasInsufficientFunds() {
        WalletEntity sender = wallet(1L, "20.00");
        WalletEntity receiver = wallet(2L, "100.00");
        when(walletRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(walletRepository.findById(2L)).thenReturn(Optional.of(receiver));

        assertThrows(InsufficientFundsException.class,
                () -> transferService.transfer(1L, request(2L, "50.00", "TRF-001")));

        assertEquals(0, sender.getBalance().compareTo(new BigDecimal("20.00")));
        assertEquals(0, receiver.getBalance().compareTo(new BigDecimal("100.00")));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectNullRequest() {
        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(1L, null));
        verify(walletRepository, never()).findById(any());
    }

    @Test
    void shouldRejectNullOrNonPositiveAmount() {
        TransferRequest nullAmount = request(2L, null, "TRF-001");
        TransferRequest zeroAmount = request(2L, "0.00", "TRF-001");
        TransferRequest negativeAmount = request(2L, "-1.00", "TRF-001");

        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(1L, nullAmount));
        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(1L, zeroAmount));
        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(1L, negativeAmount));

        verify(walletRepository, never()).findById(any());
    }

    @Test
    void shouldRejectBlankReference() {
        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(1L, request(2L, "10.00", " ")));
        verify(walletRepository, never()).findById(any());
    }

    @Test
    void shouldRejectNullReceiverWalletId() {
        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(1L, request(null, "10.00", "TRF-001")));
        verify(walletRepository, never()).findById(any());
    }

    private static WalletEntity wallet(Long id, String balance) {
        WalletEntity wallet = new WalletEntity();
        wallet.setId(id);
        wallet.setBalance(new BigDecimal(balance));
        return wallet;
    }

    private static TransferRequest request(Long receiverId, String amount, String reference) {
        TransferRequest request = new TransferRequest();
        request.setReceiverWalletId(receiverId);
        request.setAmount(amount == null ? null : new BigDecimal(amount));
        request.setReference(reference);
        return request;
    }
}
