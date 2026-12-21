package com.vaultpay.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vaultpay.dto.LedgerEntryResponse;
import com.vaultpay.dto.PageResponseDTO;
import com.vaultpay.entity.AccessStatus;
import com.vaultpay.entity.LedgerEntry;
import com.vaultpay.entity.LedgerEntryType;
import com.vaultpay.entity.Transaction;
import com.vaultpay.entity.Wallet;
import com.vaultpay.repository.LedgerEntryRepository;
import com.vaultpay.repository.WalletRepository;
import com.vaultpay.service.LedgerService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class LedgerServiceImpl implements LedgerService {

	private final LedgerEntryRepository ledgerEntryRepository;
	private final WalletRepository walletRepository;

	@Override
	public PageResponseDTO<LedgerEntryResponse> getWalletLedgerEntries(
			String principleName, 
			Long walletId,
			LedgerEntryType entryType, 
			LocalDateTime from, 
			LocalDateTime to, 
			Pageable pageable) {
		validateWalletId(walletId);
		validateDateRange(from, to);
		verifyWalletAccess(principleName, walletId);
		
		Page<LedgerEntry> page = ledgerEntryRepository.findFilteredByWallet(walletId, entryType, from, to, pageable);
		
		return PageResponseDTO.from(page.map(this::toResponse));
	}
	
	@Override
	public LedgerEntryResponse getLedgerEntryById(String name, Long id) {
		LedgerEntry entry = ledgerEntryRepository.findByIdWithDetails(id).orElseThrow(() -> new NoSuchElementException("Ledger entry not found: " + id));
		verifyWalletAccess(name, entry.getWallet().getId());
		return toResponse(entry);	
	}
	
	@Override
	public List<LedgerEntryResponse> getLedgerEntriesByTransaction(String name, String referenceNumber) {
		
		List<LedgerEntry> entries = ledgerEntryRepository.findByTransactionReferenceWithDetails(referenceNumber);
		
		List<LedgerEntryResponse> accessibleEntries = entries.stream()
				.filter(entry -> hasWalletAccess(name, entry.getWallet().getId()))
				.map(this::toResponse)
				.toList();
		
		if(accessibleEntries.isEmpty()) {
			throw new NoSuchElementException("No ledger entries found for transaction number: " + referenceNumber);
		}
		
		return accessibleEntries;
	}

	@Override
	public PageResponseDTO<LedgerEntryResponse> getAllLedgerEntriesForAdmin(Long walletId, Long transactionId,
			String referenceNumber, LedgerEntryType entryType, LocalDateTime from, LocalDateTime to, Pageable pageable) {
		
		validateDateRange(from, to);
		String normalizedReferenceNumber = referenceNumber == null || referenceNumber.isBlank()
				? null
				: referenceNumber.trim();
		
		Page<LedgerEntry> page = ledgerEntryRepository.findAllFilteredForAdmin(
				walletId, transactionId, normalizedReferenceNumber, entryType, from, to, pageable);
		
		return PageResponseDTO.from(page.map(this::toResponse));
	}

	@Override
	public PageResponseDTO<LedgerEntryResponse> getUserLedgerEntriesForAdmin(
			Long userId, Pageable pageable) {

		Page<LedgerEntry> page =
				ledgerEntryRepository.findAllByWalletOwnerIdForAdmin(userId, pageable);

		return PageResponseDTO.from(page.map(this::toResponse));
	}

	@Override
	@Transactional
	public LedgerEntry recordCredit(
			Transaction transaction, Wallet wallet, BigDecimal amount, BigDecimal balanceAfter) {
		
		LedgerEntry entry = new LedgerEntry(
				transaction, wallet, LedgerEntryType.CREDIT, amount, balanceAfter);
		
		return ledgerEntryRepository.save(entry);
	}
	
	@Override
    @Transactional
    public LedgerEntry recordDebit(
            Transaction transaction, Wallet wallet, BigDecimal amount, BigDecimal balanceAfter) {
        LedgerEntry entry = new LedgerEntry(
                transaction, wallet, LedgerEntryType.DEBIT, amount, balanceAfter);
        return ledgerEntryRepository.save(entry);
    }
	
	private void verifyWalletAccess(String name, Long walletId) {
	    if (!hasWalletAccess(name, walletId)) {
	        throw new AccessDeniedException(
	                "Access denied for wallet: " + walletId);
	    }
	}

	private boolean hasWalletAccess(String name, Long walletId) {
	    if (name == null || name.isBlank()) {
	        throw new AccessDeniedException("Unauthenticated");
	    }

	    Wallet wallet = walletRepository.findById(walletId)
	            .orElseThrow(() ->
	                    new NoSuchElementException("Wallet not found"));

	    boolean isOwner = wallet.getOwner() != null
	            && name.equalsIgnoreCase(wallet.getOwner().getEmail());

	    boolean hasActiveSharedAccess =
	            walletRepository.hasActiveSharedAccess(
	                    walletId, name, AccessStatus.ACTIVE);

	    return isOwner || hasActiveSharedAccess;
	}
	
	private void validateWalletId(Long walletId) {
        if (walletId == null || walletId <= 0) {
            throw new IllegalArgumentException("Invalid walletId: " + walletId);
        }
    }
	
	private void validateDateRange(LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("'from' timestamp must not be after 'to' timestamp");
        }
    }
	
	private LedgerEntryResponse toResponse(LedgerEntry entry) {
        return new LedgerEntryResponse(
                entry.getId(),
                entry.getTransaction().getId(),
                entry.getTransaction().getReferenceNumber(),
                entry.getWallet().getId(),
                entry.getEntryType(),
                entry.getAmount(),
                entry.getBalanceAfter(),
                entry.getCreatedAt());
    }

}
