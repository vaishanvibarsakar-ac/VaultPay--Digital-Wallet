
package com.vaultpay.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vaultpay.entity.AccessStatus;
import com.vaultpay.entity.Wallet;

import jakarta.persistence.LockModeType;

public interface WalletRepository
        extends JpaRepository<Wallet, Long> {

    // Find wallet by owner
    Optional<Wallet> findFirstByOwner_Id(Long userId);

    // Check whether customer already has a wallet
    boolean existsByOwner_Id(Long userId);

    // Find a specific wallet belonging to a customer
    Optional<Wallet> findByIdAndOwner_Id(
            Long walletId,
            Long userId);

    // Fetch wallet with pessimistic write lock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT w FROM Wallet w
           WHERE w.id = :walletId
           AND w.owner.id = :userId
           """)
    Optional<Wallet> findByIdAndOwner_IdForUpdate(
            @Param("walletId") Long walletId,
            @Param("userId") Long userId);
    
    @Query("""
            SELECT CASE WHEN COUNT(wa) > 0 THEN true ELSE false END
            FROM WalletAccess wa
            WHERE wa.wallet.id = :walletId
              AND LOWER(wa.user.email) = LOWER(:email)
              AND wa.status = :status
            """)
     boolean hasActiveSharedAccess(
             @Param("walletId") Long walletId,
             @Param("email") String email,
             @Param("status") AccessStatus status);
}
