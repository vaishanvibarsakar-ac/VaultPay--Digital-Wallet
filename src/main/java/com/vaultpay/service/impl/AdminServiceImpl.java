package com.vaultpay.service.impl;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vaultpay.dto.AdminDashboardStats;
import com.vaultpay.dto.AdminUserListItem;
import com.vaultpay.dto.PageResponseDTO;
import com.vaultpay.entity.Role;
import com.vaultpay.entity.TransactionStatus;
import com.vaultpay.entity.UserStatus;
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
		return new AdminDashboardStats(
                userRepository.countByRole(Role.CUSTOMER),
                userRepository.countByRoleAndStatus(Role.CUSTOMER, UserStatus.ACTIVE),
                userRepository.countByRoleAndStatus(Role.CUSTOMER, UserStatus.BLOCKED),
                userRepository.countByRoleAndStatus(Role.CUSTOMER, UserStatus.INACTIVE),
                walletRepository.count(),
                walletRepository.countByStatus(WalletStatus.ACTIVE),
                walletRepository.countByStatus(WalletStatus.BLOCKED),
                walletRepository.countByStatus(WalletStatus.CLOSED),
                transactionRepository.count(),
                transactionRepository.countByStatus(TransactionStatus.SUCCESS),
                transactionRepository.countByStatus(TransactionStatus.FAILED),
                transactionRepository.countByStatus(TransactionStatus.PENDING),
                transactionRepository.countByStatus(TransactionStatus.REVERSED));
	}

	@Override
	public PageResponseDTO<AdminUserListItem> getUsers(String search, UserStatus status, Pageable pageable) {
		
		return PageResponseDTO.from(
				userRepository.findAdminUsers(
						Role.CUSTOMER, status, search, pageable)
				.map(user -> new AdminUserListItem(
						user.getId(),
						user.getFullName(),
						user.getEmail(),
						user.getPhone(),
						user.getStatus(),
						user.getCreatedAt()
						)));
	}

}
