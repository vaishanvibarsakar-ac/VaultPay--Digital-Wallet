
package com.vaultpay.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.vaultpay.dto.WalletResponse;
import com.vaultpay.entity.User;
import com.vaultpay.entity.Wallet;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.repository.WalletRepository;

@ExtendWith(MockitoExtension.class)
class WalletServiceImplTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WalletServiceImpl walletService;
    

@Test
void testCreateWalletSuccess() {

    // Arrange: Prepare test data
    Long userId = 1L;

    User user = mock(User.class);
    when(user.getUserId()).thenReturn(userId);

    Wallet savedWallet = mock(Wallet.class);

    when(savedWallet.getWalletId()).thenReturn(101L);
    when(savedWallet.getUser()).thenReturn(user);
    when(savedWallet.getBalance()).thenReturn(BigDecimal.ZERO);
    when(savedWallet.getCurrency()).thenReturn("INR");
    when(savedWallet.getStatus())
            .thenReturn(Wallet.WalletStatus.ACTIVE);

    when(walletRepository.existsByUser_UserId(userId))
            .thenReturn(false);

    when(userRepository.findById(userId))
            .thenReturn(Optional.of(user));

    when(walletRepository.save(any(Wallet.class)))
            .thenReturn(savedWallet);

    // Act: Execute service method
    WalletResponse response = walletService.createWallet(userId);

    // Assert: Verify expected result
    assertNotNull(response);

    // Verify repository save method was called
    verify(walletRepository, times(1)).save(any(Wallet.class));
}



@Test
void testCreateDuplicateWallet() {

    // Arrange
    Long userId = 1L;

    when(walletRepository.existsByUser_UserId(userId))
            .thenReturn(true);

    // Act and Assert
    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> walletService.createWallet(userId)
    );

    // Verify error message
    assertEquals("Wallet already exists", exception.getMessage());

    // Verify wallet is not saved again
    verify(walletRepository, never()).save(any(Wallet.class));
}


}
