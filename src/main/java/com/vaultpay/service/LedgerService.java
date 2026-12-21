package com.vaultpay.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;

import com.vaultpay.dto.LedgerEntryResponse;
import com.vaultpay.dto.PageResponseDTO;
import com.vaultpay.entity.LedgerEntry;
import com.vaultpay.entity.LedgerEntryType;
import com.vaultpay.entity.Transaction;
import com.vaultpay.entity.Wallet;

public interface LedgerService {

	LedgerEntryResponse getLedgerEntryById(String name, Long id);

	PageResponseDTO<LedgerEntryResponse> getWalletLedgerEntries(String name, Long walletId, LedgerEntryType entryType,
			LocalDateTime from, LocalDateTime to, Pageable pageable);

	List<LedgerEntryResponse> getLedgerEntriesByTransaction(String name, String referenceCode);

	PageResponseDTO<LedgerEntryResponse> getAllLedgerEntriesForAdmin(Long walletId, Long transactionId,
			String referenceCode, LedgerEntryType entryType, LocalDateTime from, LocalDateTime to, Pageable pageable);

	PageResponseDTO<LedgerEntryResponse> getUserLedgerEntriesForAdmin(
			Long userId, Pageable pageable);

	LedgerEntry recordCredit(
            Transaction transaction, Wallet wallet, BigDecimal amount, BigDecimal balanceAfter);

    LedgerEntry recordDebit(
            Transaction transaction, Wallet wallet, BigDecimal amount, BigDecimal balanceAfter);
}
