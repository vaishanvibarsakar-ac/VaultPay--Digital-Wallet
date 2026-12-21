package com.vaultpay.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vaultpay.dto.AdminUserDetails;
import com.vaultpay.dto.AdminUserListItem;
import com.vaultpay.dto.LedgerEntryResponse;
import com.vaultpay.dto.PageResponseDTO;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.service.AdminService;
import com.vaultpay.service.LedgerService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

	private final AdminService adminService;
	private final LedgerService ledgerService;

	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		model.addAttribute("stats", adminService.getDashboardStats());
		return "admin/dashboard";
	}

	@GetMapping("/users")
	public String listUsers(@RequestParam(required = false) String search,
			@RequestParam(required = false) UserStatus status, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, Model model) {

		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 100);

		Pageable pageable = PageRequest.of(safePage, safeSize,
				Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));

		PageResponseDTO<AdminUserListItem> result = adminService.getUsers(search, status, pageable);

		model.addAttribute("users", result.content());
		model.addAttribute("currentPage", result.page());
		model.addAttribute("pageSize", result.size());
		model.addAttribute("totalElements", result.totalElements());
		model.addAttribute("totalPages", result.totalPages());
		model.addAttribute("lastPage", result.last());
		model.addAttribute("search", search);
		model.addAttribute("status", status);
		model.addAttribute("statuses", UserStatus.values());

		return "admin/users";
	}

	@GetMapping("/users/{userId}")
	public String userDetails(
			@PathVariable Long userId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			Model model) {

		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(
				safePage,
				safeSize,
				Sort.by(Sort.Direction.DESC, "createdAt")
						.and(Sort.by(Sort.Direction.DESC, "id")));

		AdminUserDetails user = adminService.getUserDetails(userId);
		PageResponseDTO<LedgerEntryResponse> ledger =
				ledgerService.getUserLedgerEntriesForAdmin(userId, pageable);

		model.addAttribute("user", user);
		model.addAttribute("ledgerEntries", ledger.content());
		model.addAttribute("currentPage", ledger.page());
		model.addAttribute("pageSize", ledger.size());
		model.addAttribute("totalElements", ledger.totalElements());
		model.addAttribute("totalPages", ledger.totalPages());
		model.addAttribute("lastPage", ledger.last());
		return "admin/user-detail";
	}

	@PostMapping({"/users/delete", "/users/{userId}/delete"})
	public String deleteUser(
			@RequestParam(required = false) Long id,
			@PathVariable(required = false) Long userId,
			RedirectAttributes redirectAttributes) {
		Long resolvedUserId = id != null ? id : userId;
		if (resolvedUserId == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "User ID is required.");
			return "redirect:/admin/users";
		}

		try {
			adminService.deactivateUser(resolvedUserId);
			redirectAttributes.addFlashAttribute("successMessage", "Customer deleted successfully.");
		} catch (RuntimeException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/admin/users";
	}

	@PostMapping("/users/{userId}/block")
	public String blockUser(@PathVariable Long userId, RedirectAttributes redirectAttributes) {

		adminService.blockUser(userId);
		redirectAttributes.addFlashAttribute("successMessage", "Customer blocked.");
		return "redirect:/admin/users/" + userId;
	}

	@PostMapping("/users/{userId}/unblock")
	public String unblockUser(@PathVariable Long userId, RedirectAttributes redirectAttributes) {

		adminService.unblockUser(userId);
		redirectAttributes.addFlashAttribute("successMessage", "Customer unblocked.");
		return "redirect:/admin/users/" + userId;
	}

	@PostMapping("/wallets/{walletId}/block")
	public String blockWallet(@PathVariable Long walletId, RedirectAttributes redirectAttributes) {

		Long ownerId = adminService.blockWallet(walletId);
		redirectAttributes.addFlashAttribute("successMessage", "Wallet blocked.");
		return "redirect:/admin/users/" + ownerId;
	}

	@PostMapping("/wallets/{walletId}/unblock")
	public String unblockWallet(@PathVariable Long walletId, RedirectAttributes redirectAttributes) {

		Long ownerId = adminService.unblockWallet(walletId);
		redirectAttributes.addFlashAttribute("successMessage", "Wallet unblocked.");
		return "redirect:/admin/users/" + ownerId;
	}

}
