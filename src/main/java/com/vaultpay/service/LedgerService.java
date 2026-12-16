package com.vaultpay.service;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Pageable;

import com.vaultpay.dto.LedgerEntryResponse;
import com.vaultpay.dto.PageResponseDTO;
import com.vaultpay.entity.LedgerEntryType;

public interface LedgerService {

	LedgerEntryResponse getLedgerEntryById(String name, Long id);

	PageResponseDTO<LedgerEntryResponse> getWalletLedgerEntries(String name, Long walletId, LedgerEntryType entryType,
			Instant from, Instant to, Pageable pageable);

	List<LedgerEntryResponse> getLedgerEntriesByTransaction(String name, String referenceCode);

	PageResponseDTO<LedgerEntryResponse> getAllLedgerEntriesForAdmin(Long walletId, Long transactionId,
			String referenceCode, LedgerEntryType entryType, Instant from, Instant to, Pageable pageable);

}
