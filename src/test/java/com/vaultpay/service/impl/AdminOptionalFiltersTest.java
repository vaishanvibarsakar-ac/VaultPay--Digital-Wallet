package com.vaultpay.service.impl;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.vaultpay.entity.Role;
import com.vaultpay.repository.LedgerEntryRepository;
import com.vaultpay.repository.TransactionRepository;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.repository.WalletRepository;

@ExtendWith(MockitoExtension.class)
class AdminOptionalFiltersTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    @InjectMocks
    private AdminServiceImpl adminService;

    @InjectMocks
    private LedgerServiceImpl ledgerService;

    @Test
    void blankUserSearchIsTreatedAsOmitted() {
        Pageable pageable = PageRequest.of(0, 20);
        when(userRepository.findAdminUsers(Role.CUSTOMER, null, null, pageable))
                .thenReturn(Page.empty(pageable));

        adminService.getUsers("   ", null, pageable);

        verify(userRepository).findAdminUsers(Role.CUSTOMER, null, null, pageable);
    }

    @Test
    void blankLedgerReferenceNumberIsTreatedAsOmitted() {
        Pageable pageable = PageRequest.of(0, 20);
        when(ledgerEntryRepository.findAllFilteredForAdmin(
                null, null, null, null, null, null, pageable))
                .thenReturn(Page.empty(pageable));

        ledgerService.getAllLedgerEntriesForAdmin(
                null, null, "   ", null, null, null, pageable);

        verify(ledgerEntryRepository).findAllFilteredForAdmin(
                null, null, null, null, null, null, pageable);
    }
}
