package com.payflow.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.payflow.dto.TransferRequest;
import com.payflow.service.TransferService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;

    // Dependency Injection
    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public void transfer(@RequestParam Long senderWalletId, @Valid @RequestBody TransferRequest request) {

        transferService.transfer(senderWalletId, request);

    }
}
