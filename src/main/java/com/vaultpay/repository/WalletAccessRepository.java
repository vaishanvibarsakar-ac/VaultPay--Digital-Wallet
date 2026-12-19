
package com.vaultpay.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vaultpay.entity.AccessStatus;
import com.vaultpay.entity.WalletAccess;

public interface WalletAccessRepository
        extends JpaRepository<WalletAccess, Long> {

    Optional<WalletAccess> findByWallet_IdAndUser_Id(
            Long walletId, Long userId);

    Optional<WalletAccess> findByWallet_IdAndUser_IdAndAccessStatus(
            Long walletId, Long userId, AccessStatus accessStatus);

    boolean existsByWallet_IdAndUser_Id(
            Long walletId, Long userId);

    List<WalletAccess> findByWallet_Id(Long walletId);

    List<WalletAccess> findByWallet_IdAndAccessStatus(
            Long walletId, AccessStatus accessStatus);

    // Get pending wallet invitations for a user
    List<WalletAccess> findByUser_IdAndAccessStatus(
            Long userId, AccessStatus accessStatus);
}
