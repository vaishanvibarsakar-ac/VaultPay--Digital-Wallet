package com.vaultpay.service.impl;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vaultpay.dto.AdminDashboardStats;
import com.vaultpay.dto.AdminUserDetails;
import com.vaultpay.dto.AdminUserListItem;
import com.vaultpay.dto.AdminWalletDetails;
import com.vaultpay.dto.PageResponseDTO;
import com.vaultpay.entity.Role;
import com.vaultpay.entity.TransactionStatus;
import com.vaultpay.entity.User;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.entity.Wallet;
import com.vaultpay.entity.WalletStatus;
import com.vaultpay.repository.TransactionRepository;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.repository.WalletRepository;
import com.vaultpay.service.AdminService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

	private final UserRepository userRepository;
	private final WalletRepository walletRepository;
	private final TransactionRepository transactionRepository;

	@Override
	public AdminDashboardStats getDashboardStats() {
		return new AdminDashboardStats(userRepository.countByRole(Role.CUSTOMER),
				userRepository.countByRoleAndStatus(Role.CUSTOMER, UserStatus.ACTIVE),
				userRepository.countByRoleAndStatus(Role.CUSTOMER, UserStatus.BLOCKED),
				userRepository.countByRoleAndStatus(Role.CUSTOMER, UserStatus.INACTIVE), walletRepository.count(),
				walletRepository.countByStatus(WalletStatus.ACTIVE),
				walletRepository.countByStatus(WalletStatus.BLOCKED),
				walletRepository.countByStatus(WalletStatus.CLOSED), transactionRepository.count(),
				transactionRepository.countByStatus(TransactionStatus.SUCCESS),
				transactionRepository.countByStatus(TransactionStatus.FAILED),
				transactionRepository.countByStatus(TransactionStatus.PENDING),
				transactionRepository.countByStatus(TransactionStatus.REVERSED));
	}

	@Override
	public PageResponseDTO<AdminUserListItem> getUsers(String search, UserStatus status, Pageable pageable) {
		String normalizedSearch = search == null || search.isBlank() ? null : search.trim();

		return PageResponseDTO.from(userRepository.findAdminUsers(Role.CUSTOMER, status, normalizedSearch, pageable)
				.map(user -> new AdminUserListItem(user.getId(), user.getFullName(), user.getEmail(), user.getPhone(),
						user.getStatus(), user.getCreatedAt())));
	}

	@Override
	public AdminUserDetails getUserDetails(Long userId) {
		User user = getCustomer(userId);

		List<AdminWalletDetails> wallets = walletRepository.findByOwner_IdOrderByCreatedAtDesc(userId).stream()
				.map(wallet -> new AdminWalletDetails(wallet.getId(), wallet.getBalance(),
						wallet.getStatus(), wallet.getCreatedAt()))
				.toList();

		return new AdminUserDetails(user.getId(), user.getFullName(), user.getEmail(), user.getPhone(),
				user.getStatus(), user.getCreatedAt(), wallets);
	}

	@Override
	@Transactional
	public void blockUser(Long userId) {
		User user = getCustomer(userId);

		if (user.getStatus() == UserStatus.BLOCKED) {
			return;
		}
		if (user.getStatus() != UserStatus.ACTIVE) {
			throw new IllegalStateException("Only active customers can be blocked");
		}

		user.setStatus(UserStatus.BLOCKED);
	}

	@Override
	@Transactional
	public void unblockUser(Long userId) {
		User user = getCustomer(userId);

		if (user.getStatus() == UserStatus.ACTIVE) {
			return;
		}
		if (user.getStatus() != UserStatus.BLOCKED) {
			throw new IllegalStateException("Only blocked customers can be unblocked");
		}

		user.setStatus(UserStatus.ACTIVE);
	}

	@Override
	@Transactional
	public void deactivateUser(Long userId) {
		User user = getCustomer(userId);

		if (user.getStatus() == UserStatus.INACTIVE) {
			return;
		}

		user.setStatus(UserStatus.INACTIVE);
	}

	@Override
	@Transactional
	public Long blockWallet(Long walletId) {
		Wallet wallet = getWallet(walletId);

		if (wallet.getStatus() == WalletStatus.BLOCKED) {
			return wallet.getOwner().getId();
		}
		if (wallet.getStatus() != WalletStatus.ACTIVE) {
			throw new IllegalStateException("Only active wallets can be blocked");
		}

		wallet.setStatus(WalletStatus.BLOCKED);
		return wallet.getOwner().getId();
	}

	@Override
	@Transactional
	public Long unblockWallet(Long walletId) {
		Wallet wallet = getWallet(walletId);

		if (wallet.getStatus() == WalletStatus.ACTIVE) {
			return wallet.getOwner().getId();
		}
		if (wallet.getStatus() != WalletStatus.BLOCKED) {
			throw new IllegalStateException("Only blocked wallets can be unblocked");
		}

		wallet.setStatus(WalletStatus.ACTIVE);
		return wallet.getOwner().getId();
	}

	private User getCustomer(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("Customer not found"));

		if (user.getRole() != Role.CUSTOMER) {
			throw new IllegalArgumentException("Customer not found");
		}

		return user;
	}

	private Wallet getWallet(Long walletId) {
		Wallet wallet = walletRepository.findById(walletId)
				.orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

		if (wallet.getOwner().getRole() != Role.CUSTOMER) {
			throw new IllegalArgumentException("Wallet not found");
		}

		return wallet;
	}
}
