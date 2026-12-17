
package com.vaultpay.service;

import java.util.List;

import com.vaultpay.dto.ShareWalletRequest;
import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;

public interface WalletService {

    // Create a wallet for a customer
    WalletResponse createWallet(Long userId);

    // Get wallet balance
    WalletResponse getWalletBalance(Long userId);

    // Get wallet details
    WalletResponse getWalletDetails(Long userId);

    // Get all wallets owned by or shared with a user
    List<WalletResponse> getAccessibleWallets(Long userId);

    // Get a particular accessible wallet
    WalletResponse getWalletById(Long userId, Long walletId);

    // Add money to wallet
    WalletResponse topUpWallet(
            Long userId, Long walletId, TopUpRequest request);

    // Share wallet with another customer
    void shareWallet(
            Long ownerId, Long walletId, ShareWalletRequest request);

    // Accept a wallet-sharing invitation
    void acceptWalletInvitation(
            Long userId, Long walletId);

    // Revoke a shared user's access
    void revokeWalletAccess(
            Long ownerId, Long walletId, Long targetUserId);
}
