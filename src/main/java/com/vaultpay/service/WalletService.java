
package com.vaultpay.service;

import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;

public interface WalletService {

    // Create new wallet
    WalletResponse createWallet(Long userId);

    // Check wallet balance
    WalletResponse getWalletBalance(Long userId);

    // Get complete wallet details
    WalletResponse getWalletDetails(Long userId);

    // Get specific wallet
    WalletResponse getWalletById(Long userId, Long walletId);

    // Add money to specific wallet
    WalletResponse topUpWallet(
            Long userId,
            Long walletId,
            TopUpRequest request);
}
