package com.payflow.dto;

import java.math.BigDecimal;

public class WalletResponse {
    private Long walletId;
    private String ownerName;
    private BigDecimal balance;

    public WalletResponse(Long walletId, String ownerName, BigDecimal balance) {
        this.walletId = walletId;
        this.ownerName = ownerName;
        this.balance = balance;
    }

    public Long getWalletId() {
        return walletId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
