package com.payflow.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.payflow.dto.RegisterUserRequest;
import com.payflow.dto.WalletResponse;
import com.payflow.service.WalletService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final WalletService walletService;

    public AuthController(WalletService walletService) {
        this.walletService = walletService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register")
    public WalletResponse postCreateWallet(@Valid @RequestBody RegisterUserRequest request) {
        // TODO: process POST request

        return walletService.registerUser(request);
    }
}
