package com.vaultpay.service;

import org.springframework.data.domain.Pageable;

import com.vaultpay.dto.AdminDashboardStats;
import com.vaultpay.dto.AdminUserDetails;
import com.vaultpay.dto.AdminUserListItem;
import com.vaultpay.dto.PageResponseDTO;
import com.vaultpay.entity.UserStatus;

public interface AdminService {

	AdminDashboardStats getDashboardStats();

	PageResponseDTO<AdminUserListItem> getUsers(String search, UserStatus status, Pageable pageable);

    AdminUserDetails getUserDetails(Long userId);

    void blockUser(Long userId);

    void unblockUser(Long userId);

    void deactivateUser(Long userId);

    Long blockWallet(Long walletId);

    Long unblockWallet(Long walletId);

}

