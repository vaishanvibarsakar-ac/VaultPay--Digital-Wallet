
package com.vaultpay.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vaultpay.dto.BeneficiaryResponseDTO;
import com.vaultpay.dto.TransactionResponseDTO;
import com.vaultpay.service.BeneficiaryService;
import com.vaultpay.service.TransactionService;

import lombok.RequiredArgsConstructor;

//@RestController
@Controller
//@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

	private final TransactionService transactionService;
	private final BeneficiaryService beneficiaryService;

	@ResponseBody
	@PostMapping("/api/transactions/transfer")
	public ResponseEntity<TransactionResponseDTO> transferMoney(@RequestParam Long userId,
			@RequestParam Long sourceWalletId, @RequestParam Long recipientUserId, @RequestParam BigDecimal amount,
			@RequestHeader("Idempotency-Key") String idempotencyKey) {

		TransactionResponseDTO response = transactionService.transferMoney(userId, sourceWalletId, recipientUserId,
				amount, idempotencyKey);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	@ResponseBody
	@GetMapping("/api/transactions/user/{userId}")
	public ResponseEntity<List<TransactionResponseDTO>> getMyTransactions(@PathVariable Long userId) {

		return ResponseEntity.ok(transactionService.getMyTransactions(userId));
	}

	@ResponseBody
	@GetMapping("/api/transactions/wallet/{walletId}")
	public ResponseEntity<List<TransactionResponseDTO>> getWalletTransactions(@PathVariable Long walletId) {

		return ResponseEntity.ok(transactionService.getWalletTransactions(walletId));
	}

	// Show Transfer Money Page
	@GetMapping("/transactions/transfer/{userId}")
	public String showTransferPage(@PathVariable Long userId, Model model) {

		List<BeneficiaryResponseDTO> beneficiaries = beneficiaryService.getMyBeneficiaries(userId);

		model.addAttribute("beneficiaries", beneficiaries);
		model.addAttribute("userId", userId);

		// Generate unique key for this transfer attempt
		model.addAttribute("idempotencyKey", UUID.randomUUID().toString());

		return "transactions/transfer";
	}

	// Transfer Money using Thymeleaf
	@PostMapping("/transactions/transfer")
	public String transferMoneyFromPage(@RequestParam Long userId, @RequestParam Long sourceWalletId,
			@RequestParam Long recipientUserId, @RequestParam BigDecimal amount, @RequestParam String idempotencyKey,
			RedirectAttributes redirectAttributes) {

		try {

			TransactionResponseDTO response = transactionService.transferMoney(userId, sourceWalletId, recipientUserId,
					amount, idempotencyKey);

			redirectAttributes.addFlashAttribute("transaction", response);

			return "redirect:/transactions/confirmation";

		} catch (Exception e) {

			redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());

			return "redirect:/transactions/transfer/" + userId;
		}
	}

	// Show Transfer Confirmation Page
	@GetMapping("/transactions/confirmation")
	public String showTransferConfirmationPage() {

		return "transactions/confirmation";
	}
}
