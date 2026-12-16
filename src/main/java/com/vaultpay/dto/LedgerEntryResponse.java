package com.vaultpay.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.vaultpay.entity.LedgerEntryType;

public record LedgerEntryResponse(
        Long id,
        Long transactionId,
        String referenceNumber,
        Long walletId,
        LedgerEntryType entryType,
        BigDecimal amount,
        BigDecimal balanceAfter,
        LocalDateTime createdAt) {
}