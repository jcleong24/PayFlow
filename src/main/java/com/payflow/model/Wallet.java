package com.payflow.model;

import java.math.BigDecimal;

// 1st milestone - Create Wallet with private fields and controlled state changes.
// Create a wallet class that represent a user's digital wallet
// - wallet id
// - owner name
// - deposits
// - withdrawals
// - balance validation

public class Wallet {
    private Long walletId;
    private String ownerName;
    private BigDecimal balance; // Declare as private to protect internal state of Wallet object. Instead, they
                                // must use controlled method such as deposit and withdraws, where we can
                                // enforce validation rules and maintain data integrity.

    // Step 2: Create a constructor and initial balance validation
    public Wallet(Long walletId, String ownerName) {

        if (walletId == null || ownerName == null || ownerName.isBlank()) {
            throw new IllegalArgumentException("Wallet ID and owner name cannot be null or blank.");
        }

        this.walletId = walletId;
        this.ownerName = ownerName;
        this.balance = BigDecimal.ZERO; // Initialize balance to zero

    }

    public Long getWalletId() {
        return walletId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    // Step 3: Create a getter for balance
    public BigDecimal getBalance() {
        return balance;
    }

    // Step 4: Implement deposit()
    public void deposit(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }

        balance = balance.add(amount);
    }

    // Step 5: Implement withdraw()
    public void withdraw(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }

        if (balance.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        balance = balance.subtract(amount);
    }
}