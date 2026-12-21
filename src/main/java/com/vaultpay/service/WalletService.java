
package com.vaultpay.service;

import java.util.List;

import com.vaultpay.dto.ShareWalletRequest;
import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;
import com.vaultpay.dto.UpdateWalletCurrencyRequest;
import com.vaultpay.dto.UpdateWalletStatusRequest;
import com.vaultpay.dto.UpdateWalletPermissionRequest;
import com.vaultpay.entity.WalletAccess;

public interface WalletService {

    WalletResponse createWallet(Long userId);

    WalletResponse getWalletBalance(Long userId);

    WalletResponse getWalletDetails(Long userId);

    List<WalletResponse> getAccessibleWallets(Long userId);

    List<WalletResponse> getTransferableWallets(Long userId);

    WalletResponse getWalletById(Long userId, Long walletId);

    WalletResponse topUpWallet(
            Long userId, Long walletId, TopUpRequest request);

    void shareWallet(
            Long ownerId, Long walletId, ShareWalletRequest request);

    void acceptWalletInvitation(Long userId, Long walletId);

    void revokeWalletAccess(
            Long ownerId, Long walletId, Long targetUserId);

    WalletResponse updateWalletCurrency(
            Long ownerId, Long walletId,
            UpdateWalletCurrencyRequest request);

    WalletResponse updateWalletStatus(
            Long ownerId, Long walletId,
            UpdateWalletStatusRequest request);

    List<WalletAccess> getSharedWalletMembers(
            Long requesterId, Long walletId);

    void updateSharedWalletPermission(
            Long ownerId, Long walletId, Long targetUserId,
            UpdateWalletPermissionRequest request);
    
 // Get pending wallet invitations for a user
    List<WalletAccess> getPendingWalletInvitations(Long userId);
}
