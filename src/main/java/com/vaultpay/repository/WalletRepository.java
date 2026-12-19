package com.vaultpay.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vaultpay.entity.AccessStatus;
import com.vaultpay.entity.LedgerEntry;
import com.vaultpay.entity.LedgerEntryType;
import com.vaultpay.entity.Wallet;

import jakarta.persistence.LockModeType;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    // Find the first wallet owned by a customer
    Optional<Wallet> findFirstByOwner_Id(Long userId);

    // Check whether a customer already owns a wallet
    boolean existsByOwner_Id(Long userId);

    // Find a wallet belonging to its primary owner
    Optional<Wallet> findByIdAndOwner_Id(Long walletId, Long userId);

    // Get all wallets owned by or actively shared with a user
    @Query("""
        SELECT DISTINCT w
        FROM Wallet w
        WHERE w.owner.id = :userId
        OR EXISTS (
            SELECT wa.id
            FROM WalletAccess wa
            WHERE wa.wallet = w
            AND wa.user.id = :userId
            AND wa.accessStatus = :status
        )
        """)
    List<Wallet> findAccessibleWallets(
            @Param("userId") Long userId,
            @Param("status") AccessStatus status);

    // Find a specific wallet accessible to a user
    @Query("""
        SELECT w
        FROM Wallet w
        WHERE w.id = :walletId
        AND (
            w.owner.id = :userId
            OR EXISTS (
                SELECT wa.id
                FROM WalletAccess wa
                WHERE wa.wallet = w
                AND wa.user.id = :userId
                AND wa.accessStatus = :status
            )
        )
        """)
    Optional<Wallet> findAccessibleWalletById(
            @Param("walletId") Long walletId,
            @Param("userId") Long userId,
            @Param("status") AccessStatus status);

    // Lock an accessible wallet while updating its balance
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT w
        FROM Wallet w
        WHERE w.id = :walletId
        AND (
            w.owner.id = :userId
            OR EXISTS (
                SELECT wa.id
                FROM WalletAccess wa
                WHERE wa.wallet = w
                AND wa.user.id = :userId
                AND wa.accessStatus = :status
            )
        )
        """)
    Optional<Wallet> findAccessibleWalletByIdForUpdate(
            @Param("walletId") Long walletId,
            @Param("userId") Long userId,
            @Param("status") AccessStatus status);


    // Check whether a user has active shared access using their email
    @Query("""
        SELECT COUNT(wa) > 0
        FROM WalletAccess wa
        WHERE wa.wallet.id = :walletId
        AND LOWER(wa.user.email) = LOWER(:email)
        AND wa.accessStatus = :status
        """)
    boolean hasActiveSharedAccess(
            @Param("walletId") Long walletId,
            @Param("email") String email,
            @Param("status") AccessStatus status);

}