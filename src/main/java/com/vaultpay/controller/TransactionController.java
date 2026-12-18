
package com.vaultpay.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vaultpay.dto.TransactionResponseDTO;
import com.vaultpay.service.TransactionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponseDTO> transferMoney(
            @RequestParam Long userId,
            @RequestParam Long sourceWalletId,
            @RequestParam Long recipientUserId,
            @RequestParam BigDecimal amount,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {

        TransactionResponseDTO response =
                transactionService.transferMoney(
                        userId,
                        sourceWalletId,
                        recipientUserId,
                        amount,
                        idempotencyKey);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TransactionResponseDTO>> getMyTransactions(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                transactionService.getMyTransactions(userId));
    }

    @GetMapping("/wallet/{walletId}")
    public ResponseEntity<List<TransactionResponseDTO>> getWalletTransactions(
            @PathVariable Long walletId) {

        return ResponseEntity.ok(
                transactionService.getWalletTransactions(walletId));
    }
}
