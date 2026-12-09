package com.payflow.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionResponse {

    private Long transactionId;
    private String reference;
    private String type;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;

    public TransactionResponse(Long transactionId, String reference, String type, BigDecimal amount, String status,
            LocalDateTime createdAt) {
        this.transactionId = transactionId;
        this.reference = reference;
        this.type = type;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public String getReference() {
        return reference;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
