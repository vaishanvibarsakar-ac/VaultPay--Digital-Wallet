
package com.vaultpay.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vaultpay.dto.BeneficiaryResponseDTO;
import com.vaultpay.dto.TransactionResponseDTO;
import com.vaultpay.dto.TransferRequest;
import com.vaultpay.security.CustomUserDetails;
import com.vaultpay.service.BeneficiaryService;
import com.vaultpay.service.TransactionService;
import com.vaultpay.service.WalletService;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

//@RestController
@Controller
//@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

	private final TransactionService transactionService;
	private final BeneficiaryService beneficiaryService;
	private final WalletService walletService;

	@ResponseBody
	@PostMapping("/api/transactions/transfer")
	public ResponseEntity<TransactionResponseDTO> transferMoney( @AuthenticationPrincipal CustomUserDetails userDetails,
			@RequestParam Long sourceWalletId, @RequestParam Long recipientUserId, @RequestParam BigDecimal amount,
			@RequestHeader("Idempotency-Key") String idempotencyKey) {
		 Long userId = userDetails.getUserId();
		TransactionResponseDTO response = transactionService.transferMoney(userId, sourceWalletId, recipientUserId,
				amount, idempotencyKey);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	@ResponseBody
	@GetMapping("/api/transactions/user")
	public ResponseEntity<List<TransactionResponseDTO>> getMyTransactions(  @AuthenticationPrincipal CustomUserDetails userDetails) {
		Long userId = userDetails.getUserId();
		return ResponseEntity.ok(transactionService.getMyTransactions(userId));
	}

	@ResponseBody
	@GetMapping("/api/transactions/wallet/{walletId}")
	public ResponseEntity<List<TransactionResponseDTO>> getWalletTransactions(
			@PathVariable Long walletId,
			@AuthenticationPrincipal CustomUserDetails userDetails) {

		walletService.getWalletById(userDetails.getUserId(), walletId);
		return ResponseEntity.ok(transactionService.getWalletTransactions(walletId));
	}

	// Show Transfer Money Page
	@GetMapping("/transactions/transfer")
	public String showTransferPage( @AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
		Long userId = userDetails.getUserId();
		List<BeneficiaryResponseDTO> beneficiaries = beneficiaryService.getMyBeneficiaries(userId);
		var transferableWallets = walletService.getTransferableWallets(userId);

		model.addAttribute("beneficiaries", beneficiaries);
		model.addAttribute("transferableWallets", transferableWallets);
		model.addAttribute("userId", userId);
		model.addAttribute("wallet", walletService.getWalletDetails(userId));
		if (!model.containsAttribute("transferRequest")) {
			TransferRequest transferRequest = new TransferRequest();
			if (!transferableWallets.isEmpty()) {
				transferRequest.setSourceWalletId(transferableWallets.get(0).getWalletId());
			}
			transferRequest.setIdempotencyKey(UUID.randomUUID().toString());
			model.addAttribute("transferRequest", transferRequest);
		}

		// Generate unique key for this transfer attempt
		model.addAttribute("idempotencyKey", UUID.randomUUID().toString());

		return "transactions/transfer";
	}

	// Transfer Money using Thymeleaf
	@PostMapping("/transactions/transfer")
	public String transferMoneyFromPage(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@Valid @ModelAttribute("transferRequest") TransferRequest request,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		Long userId = userDetails.getUserId();
		if (bindingResult.hasErrors()) {
			model.addAttribute("beneficiaries", beneficiaryService.getMyBeneficiaries(userId));
			model.addAttribute("transferableWallets", walletService.getTransferableWallets(userId));
			model.addAttribute("userId", userId);
			model.addAttribute("wallet", walletService.getWalletDetails(userId));
			return "transactions/transfer";
		}
		try {
			TransactionResponseDTO response = transactionService.transferMoney(
					userId,
					request.getSourceWalletId(),
					request.getRecipientUserId(),
					request.getAmount(),
					request.getIdempotencyKey());

			redirectAttributes.addFlashAttribute("transaction", response);

			return "redirect:/transactions/confirmation";

		} catch (Exception e) {

			redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());

			return "redirect:/transactions/transfer";
		}
	}

	// Show Transfer Confirmation Page
	@GetMapping("/transactions/confirmation")
	public String showTransferConfirmationPage(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			Model model) {
		Long userId = userDetails.getUserId();
		model.addAttribute("userId", userId);
		model.addAttribute("wallet", walletService.getWalletDetails(userId));

		return "transactions/confirmation";
	}
}
