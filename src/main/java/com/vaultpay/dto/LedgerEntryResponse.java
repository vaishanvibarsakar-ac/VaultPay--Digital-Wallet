package com.vaultpay.dto;

import com.vaultpay.entity.LedgerEntryType;
import java.math.BigDecimal;
import java.time.Instant;

public record LedgerEntryResponse(
        Long id,
        Long transactionId,
        String transactionReference,
        Long walletId,
        LedgerEntryType entryType,
        BigDecimal amount,
        BigDecimal balanceAfter,
        Instant createdAt) {
}