package com.payflow.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.payflow.dto.DepositRequest;
import com.payflow.dto.WalletResponse;
import com.payflow.dto.WithdrawRequest;
import com.payflow.service.TransferService;
import com.payflow.service.WalletService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final TransferService transferService;
    private final WalletService walletService; // Give controller access to business logic

    public WalletController(WalletService walletService, TransferService transferService) {
        this.walletService = walletService;
        this.transferService = transferService;
    }

    @GetMapping("/{walletId}")
    public WalletResponse getWallet(@PathVariable Long walletId) {
        return walletService.getWallet(walletId);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/deposit")
    public void deposit(
            @RequestParam Long walletId,
            @Valid @RequestBody DepositRequest request) {

        walletService.deposit(walletId, request);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/withdraw")
    public void withdraw(@RequestParam Long walletId, @Valid @RequestBody WithdrawRequest request) {

        walletService.withdraw(walletId, request);
    }

}
