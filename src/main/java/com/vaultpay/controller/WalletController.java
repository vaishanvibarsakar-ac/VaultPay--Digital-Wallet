
package com.vaultpay.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;
import com.vaultpay.service.WalletService;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    // Create wallet
    @PostMapping("/create/{userId}")
    public ResponseEntity<WalletResponse> createWallet(
            @PathVariable Long userId) {

        WalletResponse response = walletService.createWallet(userId);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get wallet balance
    @GetMapping("/balance/{userId}")
    public ResponseEntity<WalletResponse> getWalletBalance(
            @PathVariable Long userId) {

        WalletResponse response =
                walletService.getWalletBalance(userId);

        return ResponseEntity.ok(response);
    }

    // Get wallet details
    @GetMapping("/details/{userId}")
    public ResponseEntity<WalletResponse> getWalletDetails(
            @PathVariable Long userId) {

        WalletResponse response =
                walletService.getWalletDetails(userId);

        return ResponseEntity.ok(response);
    }

    // Add money to wallet
    @PostMapping("/topup/{userId}")
    public ResponseEntity<WalletResponse> topUpWallet(
            @PathVariable Long userId,
            @Valid @RequestBody TopUpRequest request) {

        WalletResponse response =
                walletService.topUpWallet(userId, request);

        return ResponseEntity.ok(response);
    }
}
