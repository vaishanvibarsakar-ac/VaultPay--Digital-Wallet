package com.vaultpay.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.vaultpay.entity.AccessStatus;
import com.vaultpay.entity.Wallet;
import com.vaultpay.entity.WalletAccess;
import com.vaultpay.repository.TransactionRepository;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.repository.WalletAccessRepository;
import com.vaultpay.repository.WalletRepository;
import com.vaultpay.service.LedgerService;

@ExtendWith(MockitoExtension.class)
class WalletServiceImplTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private WalletAccessRepository walletAccessRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private LedgerService ledgerService;

    @InjectMocks
    private WalletServiceImpl walletService;

    @Test
    void activeSharedMemberCanViewActiveWalletMembers() {
        Long requesterId = 12L;
        Long walletId = 34L;
        List<WalletAccess> members = List.of(new WalletAccess());

        when(walletRepository.findAccessibleWalletById(
                walletId, requesterId, AccessStatus.ACTIVE))
                .thenReturn(Optional.of(new Wallet()));
        when(walletAccessRepository.findByWallet_IdAndAccessStatus(
                walletId, AccessStatus.ACTIVE))
                .thenReturn(members);

        assertEquals(members, walletService.getSharedWalletMembers(requesterId, walletId));
    }

    @Test
    void userWithoutWalletAccessCannotViewMembers() {
        Long requesterId = 12L;
        Long walletId = 34L;

        when(walletRepository.findAccessibleWalletById(
                walletId, requesterId, AccessStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> walletService.getSharedWalletMembers(requesterId, walletId));
        verify(walletAccessRepository, never())
                .findByWallet_IdAndAccessStatus(walletId, AccessStatus.ACTIVE);
    }
}
