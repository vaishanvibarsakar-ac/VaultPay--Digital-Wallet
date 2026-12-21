package com.vaultpay.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.vaultpay.entity.WalletStatus;

public record AdminWalletDetails(
        Long walletId,
        BigDecimal balance,
        WalletStatus status,
        LocalDateTime createdAt) {
}