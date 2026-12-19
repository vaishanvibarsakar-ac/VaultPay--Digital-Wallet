package com.vaultpay.dto;

public record AdminDashboardStats(
        long totalUsers,
        long activeUsers,
        long blockedUsers,
        long inactiveUsers,
        long totalWallets,
        long activeWallets,
        long blockedWallets,
        long closedWallets,
        long totalTransactions,
        long successfulTransactions,
        long failedTransactions,
        long pendingTransactions,
        long reversedTransactions) {
}