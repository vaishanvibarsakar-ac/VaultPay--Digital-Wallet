
package com.vaultpay.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;
import com.vaultpay.entity.Role;
import com.vaultpay.entity.User;
import com.vaultpay.entity.Wallet;
import com.vaultpay.entity.WalletStatus;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.repository.WalletRepository;
import com.vaultpay.service.WalletService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    // Create wallet for customer
    @Override
    public WalletResponse createWallet(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (user.getRole() != Role.CUSTOMER) {
            throw new RuntimeException(
                    "Only customers can create wallets");
        }

        // Prevent duplicate personal wallets.
        // Remove this check if you allow multiple personal wallets.
        if (walletRepository.existsByOwner_Id(userId)) {
            throw new RuntimeException(
                    "Wallet already exists");
        }

        Wallet wallet = new Wallet();

        wallet.setOwner(user);
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setCurrency("INR");
        wallet.setStatus(WalletStatus.ACTIVE);

        Wallet savedWallet = walletRepository.save(wallet);

        return convertToResponse(savedWallet);
    }

    // Check wallet balance
    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletBalance(Long userId) {

        Wallet wallet = walletRepository
                .findFirstByOwner_Id(userId)
                .orElseThrow(() ->
                        new RuntimeException("Wallet not found"));

        return convertToResponse(wallet);
    }

    // Get complete wallet details
    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletDetails(Long userId) {

        Wallet wallet = walletRepository
                .findFirstByOwner_Id(userId)
                .orElseThrow(() ->
                        new RuntimeException("Wallet not found"));

        return convertToResponse(wallet);
    }

    // Get specific wallet using wallet ID
    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletById(
            Long userId,
            Long walletId) {

        Wallet wallet = walletRepository
                .findByIdAndOwner_Id(walletId, userId)
                .orElseThrow(() ->
                        new RuntimeException("Wallet not found"));

        return convertToResponse(wallet);
    }

    // Add money to wallet
    @Override
    public WalletResponse topUpWallet(
            Long userId,
            Long walletId,
            TopUpRequest request) {

        if (request == null || request.getAmount() == null) {
            throw new RuntimeException(
                    "Top-up amount is required");
        }

        BigDecimal amount = request.getAmount();

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "Invalid top-up amount");
        }

        // Fetch wallet with pessimistic write lock
        Wallet wallet = walletRepository
                .findByIdAndOwner_IdForUpdate(walletId, userId)
                .orElseThrow(() ->
                        new RuntimeException("Wallet not found"));

        if (wallet.getStatus() != WalletStatus.ACTIVE) {
            throw new RuntimeException(
                    "Wallet is not active");
        }

        wallet.setBalance(
                wallet.getBalance().add(amount));

        Wallet updatedWallet = walletRepository.save(wallet);

        return convertToResponse(updatedWallet);
    }

    // Convert Entity to DTO
    private WalletResponse convertToResponse(Wallet wallet) {

        return new WalletResponse(
                wallet.getId(),
                wallet.getOwner().getId(),
                wallet.getBalance(),
                wallet.getCurrency(),
                wallet.getStatus().name(),
                wallet.getCreatedAt()
        );
    }
}
