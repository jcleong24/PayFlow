package com.payflow.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.payflow.dto.TransactionResponse;
import com.payflow.service.WalletService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final WalletService walletService;

    public TransactionController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public Page<TransactionResponse> getTransactionHistory(@RequestParam Long walletId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

        // Create pagination instrucctions
        // Add sorting
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return walletService.getTransactionHistory(walletId, pageable);
    }
}
