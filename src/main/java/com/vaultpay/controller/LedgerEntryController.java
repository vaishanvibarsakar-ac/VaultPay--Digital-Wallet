package com.vaultpay.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.vaultpay.dto.LedgerEntryResponse;
import com.vaultpay.dto.PageResponseDTO;
import com.vaultpay.entity.LedgerEntryType;
import com.vaultpay.security.CustomUserDetails;
import com.vaultpay.service.LedgerService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/ledger")
@RequiredArgsConstructor
public class LedgerEntryController {

	private final LedgerService ledgerService;
	
	@GetMapping
	public String getLedgerEntries(Authentication authentication, 
			@RequestParam Long walletId,
			@RequestParam(required = false) LedgerEntryType entryType,
			@RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime from,
			@RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime to,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			Model model,
			@AuthenticationPrincipal CustomUserDetails userDetails) {
		
		Pageable pageable = createPageable(page, size);
		PageResponseDTO<LedgerEntryResponse> pageData = ledgerService.getWalletLedgerEntries(authentication.getName(), walletId, entryType, from, to, pageable);

		model.addAttribute("userId", userDetails.getUserId());
		model.addAttribute("walletId", walletId);
        model.addAttribute("entryType", entryType);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("entries", pageData.content());
        model.addAttribute("currentPage", pageData.page());
        model.addAttribute("pageSize", pageData.size());
        model.addAttribute("totalElements", pageData.totalElements());
        model.addAttribute("totalPages", pageData.totalPages());
        model.addAttribute("lastPage", pageData.last());
		
        return "ledger/ledger-list";
		
	}
	
	@GetMapping("/{id}")
	public String getLedgerEntryById(
			Authentication authentication,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Long id,
			Model model) {
		
		LedgerEntryResponse ledgerEntry = ledgerService.getLedgerEntryById(authentication.getName(), id);

		model.addAttribute("userId", userDetails.getUserId());
		model.addAttribute("walletId", ledgerEntry.walletId());
		model.addAttribute("entry", ledgerEntry);
		
		return "ledger/detail";
	}
	
	@GetMapping("/transaction/{referenceNumber}")
	public String getLedgerEntriesByTransaction(
			Authentication authentication,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable String referenceNumber,
			Model model) {
		
		List<LedgerEntryResponse> entries = ledgerService.getLedgerEntriesByTransaction(authentication.getName(), referenceNumber);

		model.addAttribute("userId", userDetails.getUserId());
		if (!entries.isEmpty()) {
			model.addAttribute("walletId", entries.get(0).walletId());
		}
		model.addAttribute("referenceNumber", referenceNumber);
		model.addAttribute("entries", entries);
		
		return "ledger/transaction-ledger";
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin")
	public String getAllLedgerEntriesForAdmin(
			@RequestParam(required = false) Long walletId,
			@RequestParam(required = false) Long transactionId,
			@RequestParam(required = false) String referenceNumber,
			@RequestParam(required = false) LedgerEntryType entryType,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model
			) {
		
		Pageable pageable = createPageable(page, size);
		PageResponseDTO<LedgerEntryResponse> pageData = ledgerService.getAllLedgerEntriesForAdmin(walletId, transactionId, referenceNumber, entryType, from, to, pageable);
		
		model.addAttribute("walletId", walletId);
        model.addAttribute("transactionId", transactionId);
        model.addAttribute("referenceNumber", referenceNumber);
        model.addAttribute("entryType", entryType);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("entries", pageData.content());
        model.addAttribute("currentPage", pageData.page());
        model.addAttribute("pageSize", pageData.size());
        model.addAttribute("totalElements", pageData.totalElements());
        model.addAttribute("totalPages", pageData.totalPages());
        model.addAttribute("lastPage", pageData.last());
		
		return "ledger/admin-ledger";
		
	}
	

	private Pageable createPageable(int page, int size) {
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 100);
		return PageRequest.of(
				safePage,
				safeSize,
				Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));
	}
	
}
