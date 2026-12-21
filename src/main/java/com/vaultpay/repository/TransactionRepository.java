
package com.vaultpay.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vaultpay.entity.Transaction;
import com.vaultpay.entity.TransactionStatus;

@Repository
public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    // Find transactions performed by a user
    List<Transaction> findByUser_IdOrderByCreatedAtDesc(Long userId);

    // Find transactions from a source wallet
    List<Transaction> findBySourceWallet_IdOrderByCreatedAtDesc(Long walletId);

    // Find transactions received in a destination wallet
    List<Transaction> findByDestinationWallet_IdOrderByCreatedAtDesc(Long walletId);

    // Find the latest transactions involving a wallet as sender or recipient
    List<Transaction> findTop5BySourceWallet_IdOrDestinationWallet_IdOrderByCreatedAtDesc(
            Long sourceWalletId, Long destinationWalletId);

    // Find transaction using reference number
    Optional<Transaction> findByReferenceNumber(String referenceNumber);

    // Check duplicate reference number
    boolean existsByReferenceNumber(String referenceNumber);

    // Find all transactions of a particular user
    List<Transaction> findByUser_Id(Long userId);

	long countByStatus(TransactionStatus status);
}
