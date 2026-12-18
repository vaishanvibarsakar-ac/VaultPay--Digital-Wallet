package com.vaultpay.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vaultpay.entity.AccessStatus;
import com.vaultpay.entity.Wallet;

import jakarta.persistence.LockModeType;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findFirstByOwner_Id(Long userId);

    boolean existsByOwner_Id(Long userId);

    Optional<Wallet> findByIdAndOwner_Id(Long walletId, Long userId);

    @Query("""
        SELECT DISTINCT w FROM Wallet w
        WHERE w.owner.id = :userId
        OR EXISTS (
            SELECT wa.id FROM WalletAccess wa
            WHERE wa.wallet = w
            AND wa.user.id = :userId
            AND wa.accessStatus = :status
        )
        """)
    List<Wallet> findAccessibleWallets(
            @Param("userId") Long userId,
            @Param("status") AccessStatus status);

    @Query("""
        SELECT w FROM Wallet w
        WHERE w.id = :walletId
        AND (
            w.owner.id = :userId
            OR EXISTS (
                SELECT wa.id FROM WalletAccess wa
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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT w FROM Wallet w
        WHERE w.id = :walletId
        AND (
            w.owner.id = :userId
            OR EXISTS (
                SELECT wa.id FROM WalletAccess wa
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
    @Query("""
    	    SELECT CASE WHEN COUNT(wa) > 0 THEN true ELSE false END
    	    FROM WalletAccess wa
    	    WHERE wa.wallet.id = :walletId
    	    AND wa.user.email = :email
    	    AND wa.accessStatus = :status
    	    """)
    	boolean hasActiveSharedAccess(
    	        @Param("walletId") Long walletId,
    	        @Param("email") String email,
    	        @Param("status") AccessStatus status);
}