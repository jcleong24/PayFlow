package com.payflow.dto;

import java.math.BigDecimal;

public class DepositRequest {

    private BigDecimal amount;
    private String reference;

    public DepositRequest() {

    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

}
