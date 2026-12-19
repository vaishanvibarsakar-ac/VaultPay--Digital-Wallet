package com.vaultpay.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.vaultpay.entity.UserStatus;

public record AdminUserDetails(
        Long id,
        String fullName,
        String email,
        String phone,
        UserStatus status,
        LocalDateTime createdAt,
        List<AdminWalletDetails> wallets) {
}