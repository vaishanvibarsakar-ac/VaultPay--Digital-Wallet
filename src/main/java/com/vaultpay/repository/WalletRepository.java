
package com.vaultpay.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.vaultpay.entity.Wallet;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    // Find wallet by owner
    Optional<Wallet> findFirstByOwner_UserId(Long userId);

    // Check whether customer already has a wallet
    boolean existsByOwner_UserId(Long userId);

    // Find all wallets belonging to a customer
    List<Wallet> findAllByOwner_UserId(Long userId);

    // Find a specific wallet belonging to a customer
    Optional<Wallet> findByWalletIdAndOwner_UserId(
            Long walletId,
            Long userId
    );

    // Find wallet with pessimistic write lock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.walletId = :walletId")
    Optional<Wallet> findByIdForUpdate(
            @Param("walletId") Long walletId
    );

    // Find customer's wallet with pessimistic write lock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.walletId = :walletId AND w.owner.userId = :userId")
    Optional<Wallet> findByIdAndOwnerForUpdate(
            @Param("walletId") Long walletId,
            @Param("userId") Long userId
    );
}
