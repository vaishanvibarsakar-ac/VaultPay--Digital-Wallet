
package com.vaultpay.service;

import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;

public interface WalletService {

    // Create a new wallet for customer
    WalletResponse createWallet(Long userId);

    // Check wallet balance
    WalletResponse getWalletBalance(Long userId);

    // Get complete wallet details
    WalletResponse getWalletDetails(Long userId);

    // Get specific wallet by wallet ID
    WalletResponse getWalletById(
            Long userId,
            Long walletId);

    // Add money to wallet
    WalletResponse topUpWallet(
            Long userId,
            Long walletId,
            TopUpRequest request);
}
