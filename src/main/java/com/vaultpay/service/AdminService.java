package com.vaultpay.service;

import org.springframework.data.domain.Pageable;

import com.vaultpay.dto.AdminDashboardStats;
import com.vaultpay.dto.AdminUserListItem;
import com.vaultpay.dto.PageResponseDTO;
import com.vaultpay.entity.UserStatus;

public interface AdminService {

	AdminDashboardStats getDashboardStats();

	PageResponseDTO<AdminUserListItem> getUsers(String search, UserStatus status, Pageable pageable);

}

