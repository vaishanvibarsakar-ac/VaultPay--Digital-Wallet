package com.vaultpay.dto;

import java.time.LocalDateTime;

import com.vaultpay.entity.UserStatus;

public record AdminUserListItem(
        Long id,
        String fullName,
        String email,
        String phone,
        UserStatus status,
        LocalDateTime createdAt) {
}