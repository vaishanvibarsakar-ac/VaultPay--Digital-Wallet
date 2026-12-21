
package com.vaultpay.service;

import java.math.BigDecimal;
import java.util.List;

import com.vaultpay.dto.TransactionResponseDTO;

public interface TransactionService {

    TransactionResponseDTO transferMoney(
            Long userId,
            Long sourceWalletId,
            Long recipientUserId,
            BigDecimal amount,
            String idempotencyKey);

    List<TransactionResponseDTO> getMyTransactions(Long userId);

    List<TransactionResponseDTO> getWalletTransactions(Long walletId);

    List<TransactionResponseDTO> getRecentWalletTransactions(Long walletId);
}
