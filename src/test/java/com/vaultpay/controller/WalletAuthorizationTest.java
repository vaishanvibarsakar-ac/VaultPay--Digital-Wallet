package com.vaultpay.controller;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.ExtendedModelMap;

import com.vaultpay.dto.TransactionResponseDTO;
import com.vaultpay.security.CustomUserDetails;
import com.vaultpay.service.BeneficiaryService;
import com.vaultpay.service.TransactionService;
import com.vaultpay.service.WalletService;

@ExtendWith(MockitoExtension.class)
class WalletAuthorizationTest {

    @Mock
    private WalletService walletService;

    @Mock
    private TransactionService transactionService;

    @Mock
    private BeneficiaryService beneficiaryService;

    @Mock
    private CustomUserDetails userDetails;

    @InjectMocks
    private WalletPageController walletPageController;

    @InjectMocks
    private TransactionController transactionController;

    @Test
    void dashboardRejectsAnotherUsersPathId() {
        when(userDetails.getUserId()).thenReturn(10L);

        assertThrows(AccessDeniedException.class,
                () -> walletPageController.showDashboard(20L, userDetails, new ExtendedModelMap()));

        verifyNoInteractions(walletService, transactionService);
    }

    @Test
    void walletTransactionsRequireWalletAccessBeforeReadingHistory() {
        when(userDetails.getUserId()).thenReturn(10L);
        when(walletService.getWalletById(10L, 30L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(AccessDeniedException.class,
                () -> transactionController.getWalletTransactions(30L, userDetails));

        verify(transactionService, never()).getWalletTransactions(30L);
    }

    @Test
    void transferUsesAuthenticatedUserAsSender() {
        when(userDetails.getUserId()).thenReturn(10L);
        TransactionResponseDTO response = new TransactionResponseDTO();
        when(transactionService.transferMoney(
                10L, 30L, 40L, BigDecimal.TEN, "request-key"))
                .thenReturn(response);

        transactionController.transferMoney(
                userDetails, 30L, 40L, BigDecimal.TEN, "request-key");

        verify(transactionService).transferMoney(
                10L, 30L, 40L, BigDecimal.TEN, "request-key");
    }
}
