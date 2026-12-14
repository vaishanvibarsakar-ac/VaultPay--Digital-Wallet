
package com.vaultpay.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;
import com.vaultpay.entity.User;
import com.vaultpay.entity.Wallet;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.repository.WalletRepository;
import com.vaultpay.service.WalletService;

@Service
@Transactional
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    public WalletServiceImpl(WalletRepository walletRepository,
                             UserRepository userRepository) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
    }

    // Create wallet for customer
    @Override
    public WalletResponse createWallet(Long userId) {

        if (walletRepository.existsByUser_UserId(userId)) {
            throw new RuntimeException("Wallet already exists");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setCurrency("INR");
        wallet.setStatus(Wallet.WalletStatus.ACTIVE);

        Wallet savedWallet = walletRepository.save(wallet);

        return convertToResponse(savedWallet);
    }

    // Check wallet balance
    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletBalance(Long userId) {

        Wallet wallet = walletRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        return convertToResponse(wallet);
    }

    // Get complete wallet details
    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletDetails(Long userId) {

        Wallet wallet = walletRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        return convertToResponse(wallet);
    }

    // Add money to wallet
    @Override
    public WalletResponse topUpWallet(Long userId, TopUpRequest request) {

        Wallet wallet = walletRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getStatus() != Wallet.WalletStatus.ACTIVE) {
            throw new RuntimeException("Wallet is not active");
        }

        BigDecimal amount = request.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid top-up amount");
        }

        wallet.setBalance(wallet.getBalance().add(amount));

        Wallet updatedWallet = walletRepository.save(wallet);

        return convertToResponse(updatedWallet);
    }

    // Convert Entity to DTO
    private WalletResponse convertToResponse(Wallet wallet) {

        return new WalletResponse(
                wallet.getWalletId(),
                wallet.getUser().getUserId(),
                wallet.getBalance(),
                wallet.getCurrency(),
                wallet.getStatus().name(),
                wallet.getCreatedAt(),
                wallet.getUpdatedAt()
        );
    }
}
