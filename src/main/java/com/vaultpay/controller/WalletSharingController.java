
package com.vaultpay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vaultpay.dto.ShareWalletRequest;
import com.vaultpay.service.WalletService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletSharingController {

    private final WalletService walletService;

    // Share wallet with another customer
    @PostMapping("/{walletId}/share/{ownerId}")
    public ResponseEntity<String> shareWallet(
            @PathVariable Long walletId,
            @PathVariable Long ownerId,
            @Valid @RequestBody ShareWalletRequest request) {

        walletService.shareWallet(ownerId, walletId, request);

        return ResponseEntity.ok(
                "Wallet sharing invitation created successfully");
    }

    // Accept wallet-sharing invitation
    @PostMapping("/{walletId}/accept/{userId}")
    public ResponseEntity<String> acceptWalletInvitation(
            @PathVariable Long walletId,
            @PathVariable Long userId) {

        walletService.acceptWalletInvitation(userId, walletId);

        return ResponseEntity.ok(
                "Wallet invitation accepted successfully");
    }

    // Revoke shared user's access
    @DeleteMapping("/{walletId}/share/{ownerId}/{targetUserId}")
    public ResponseEntity<String> revokeWalletAccess(
            @PathVariable Long walletId,
            @PathVariable Long ownerId,
            @PathVariable Long targetUserId) {

        walletService.revokeWalletAccess(
                ownerId, walletId, targetUserId);

        return ResponseEntity.ok(
                "Wallet access revoked successfully");
    }
}
