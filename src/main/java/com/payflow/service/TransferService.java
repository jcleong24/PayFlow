package com.payflow.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.payflow.dto.TransferRequest;
import com.payflow.entity.WalletEntity;
import com.payflow.entity.WalletTransactionEntity;
import com.payflow.exception.DuplicateReferenceException;
import com.payflow.exception.ResourceNotFoundException;
import com.payflow.repository.WalletRepository;
import com.payflow.repository.WalletTransactionRepository;

@Service
public class TransferService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    public TransferService(
            WalletRepository walletRepository,
            WalletTransactionRepository walletTransactionRepository) {
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
    }

    @Transactional // To prevent when one condition succeeds, but receiver's deposit fails
    public void transfer(Long senderWalletId, TransferRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Request must not be null.");
        }

        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }

        if (request.getReference() == null || request.getReference().isBlank()) {
            throw new IllegalArgumentException("Transaction reference is required.");
        }

        if (request.getReceiverWalletId() == null) {
            throw new IllegalArgumentException("Receiver wallet ID is required.");
        }

        // idempotency protection (check by reference)
        if (walletTransactionRepository.existsByReference(request.getReference())) {
            throw new DuplicateReferenceException("Transaction reference already exists.");
        }

        WalletEntity senderWallet = walletRepository.findById(senderWalletId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender wallet not found."));

        WalletEntity receiverWallet = walletRepository.findById(request.getReceiverWalletId())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver wallet not found."));

        // reject transfer to same account
        if (senderWallet.getId().equals(receiverWallet.getId())) {
            throw new IllegalArgumentException("Cannot transfer to the same wallet.");
        }

        // Update wallet balances
        senderWallet.withdraw(request.getAmount());
        receiverWallet.deposit(request.getAmount());

        // 6.Create trannsaction record

        WalletTransactionEntity walletTransactionEntity = new WalletTransactionEntity();

        walletTransactionEntity.setSenderWallet(senderWallet);
        walletTransactionEntity.setReceiverWallet(receiverWallet);
        walletTransactionEntity.setAmount(request.getAmount());
        walletTransactionEntity.setType("TRANSFER");
        walletTransactionEntity.setStatus("SUCCESS");
        walletTransactionEntity.setReference(request.getReference());
        walletTransactionEntity.setCreatedAt(LocalDateTime.now());

        // 7. Save transaction
        walletTransactionRepository.save(walletTransactionEntity);
    }
}