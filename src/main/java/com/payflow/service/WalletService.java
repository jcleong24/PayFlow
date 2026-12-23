package com.payflow.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.payflow.dto.DepositRequest;
import com.payflow.dto.RegisterUserRequest;
import com.payflow.dto.TransactionResponse;
import com.payflow.dto.WalletResponse;
import com.payflow.dto.WithdrawRequest;
import com.payflow.entity.UserEntity;
import com.payflow.entity.WalletEntity;
import com.payflow.entity.WalletTransactionEntity;
import com.payflow.exception.InsufficientFundsException;
import com.payflow.exception.ResourceNotFoundException;
import com.payflow.model.Wallet;
import com.payflow.repository.UserRepository;
import com.payflow.repository.WalletRepository;
import com.payflow.repository.WalletTransactionRepository;

import jakarta.transaction.Transactional;

@Service
public class WalletService { // WalletService coordinate the business use cases and transfer

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    public WalletService(WalletRepository walletRepository, UserRepository userRepository,
            WalletTransactionRepository walletTransactionRepository) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.walletTransactionRepository = walletTransactionRepository;
    }

    public void transfer(Wallet walletFrom, Wallet walletTo, BigDecimal amount) {

        if (walletFrom == null || walletTo == null) {
            throw new IllegalArgumentException("Source and destination wallets must not be null.");
        }

        // Reject transferring to the same wallet
        if (walletFrom == walletTo) {
            throw new IllegalArgumentException("Wallet cannot be the same.");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }

        if (walletFrom.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient fund.");
        }

        // Prevent atomicity where walletFrom success but walletTo failed to desposit
        walletFrom.withdraw(amount);
        try {
            walletTo.deposit(amount);
        } catch (RuntimeException e) {

            try { // if rollback also fails
                walletFrom.deposit(amount);
            } catch (RuntimeException rollbackException) {
                e.addSuppressed(rollbackException);
            }

            throw e;
        }
    }

    public WalletResponse getWallet(Long walletId) {

        WalletEntity wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        WalletResponse walletResponse = new WalletResponse(wallet.getId(), wallet.getUser().getUsername(),
                wallet.getBalance());

        return walletResponse;
    }

    // Start building service with DTO
    public WalletResponse registerUser(RegisterUserRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Create wallet request must not be null.");
        }

        WalletEntity walletEntity = new WalletEntity();
        UserEntity userEntity = new UserEntity();

        userEntity.setUsername(request.getUsername());
        userEntity.setEmail(request.getEmail());
        userEntity.setPasswordHash(request.getPassword());
        userEntity.setCreatedAt(LocalDateTime.now());

        walletEntity.setBalance(BigDecimal.ZERO);

        UserEntity savedUser = userRepository.save(userEntity);
        walletEntity.setUser(savedUser);

        WalletEntity savedWallet = walletRepository.save(walletEntity); // Remember to save the wwallet

        WalletResponse response = new WalletResponse(savedWallet.getId(), savedWallet.getUser().getUsername(),
                savedWallet.getBalance());

        return response;
    }

    public Page<TransactionResponse> getTransactionHistory(Long walletId,
            Pageable pageable) {

        return walletTransactionRepository.findBySenderWallet_IdOrReceiverWallet_Id(walletId, walletId, pageable)
                .map(transaction -> new TransactionResponse(transaction.getId(), transaction.getReference(),
                        transaction.getType(), transaction.getAmount(), transaction.getStatus(),
                        transaction.getCreatedAt()));
    }

    @Transactional
    public void deposit(Long walletId, DepositRequest request) {
        // 1. Find wallet
        // 2. Deposit amount into wallet
        // 3. Create transaction record
        // 4. Save transaction

        WalletEntity walletEntity;
        walletEntity = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found."));

        walletEntity.deposit(request.getAmount());

        WalletTransactionEntity walletTransactionEntity = new WalletTransactionEntity();

        walletTransactionEntity.setReceiverWallet(walletEntity);
        walletTransactionEntity.setAmount(request.getAmount());
        walletTransactionEntity.setType("DEPOSIT");
        walletTransactionEntity.setStatus("SUCCESS");
        walletTransactionEntity.setReference(request.getReference());
        walletTransactionEntity.setCreatedAt(LocalDateTime.now());

        // Save Transaction,
        walletTransactionRepository.save(walletTransactionEntity);

    }

    @Transactional
    public void withdraw(Long walletId, WithdrawRequest request) {
        // 1. Find wallet
        // 2. Withdraw amount from wallet
        // 3. Create transaction record
        // 4. Save transaction

        WalletEntity walletEntity = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found."));

        walletEntity.withdraw(request.getAmount());

        WalletTransactionEntity walletTransactionEntity = new WalletTransactionEntity();
        walletTransactionEntity.setSenderWallet(walletEntity);
        walletTransactionEntity.setAmount(request.getAmount());
        walletTransactionEntity.setType("WITHDRAWAL");
        walletTransactionEntity.setStatus("SUCCESS");
        walletTransactionEntity.setReference(request.getReference());
        walletTransactionEntity.setCreatedAt(LocalDateTime.now());

        walletTransactionRepository.save(walletTransactionEntity);
    }
}
