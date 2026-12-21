package com.vaultpay.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vaultpay.entity.LedgerEntry;
import com.vaultpay.entity.LedgerEntryType;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long>{

	@Query(
            value = """
                    SELECT le FROM LedgerEntry le
                    JOIN FETCH le.transaction t
                    JOIN FETCH le.wallet w
                    WHERE w.id = :walletId
                      AND (:entryType IS NULL OR le.entryType = :entryType)
                      AND (:from IS NULL OR le.createdAt >= :from)
                      AND (:to IS NULL OR le.createdAt <= :to)
                    """,
            countQuery = """
                    SELECT COUNT(le) FROM LedgerEntry le
                    WHERE le.wallet.id = :walletId
                      AND (:entryType IS NULL OR le.entryType = :entryType)
                      AND (:from IS NULL OR le.createdAt >= :from)
                      AND (:to IS NULL OR le.createdAt <= :to)
                    """)
    Page<LedgerEntry> findFilteredByWallet(
            @Param("walletId") Long walletId,
            @Param("entryType") LedgerEntryType entryType,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

	@Query("""
			SELECT le FROM LedgerEntry le
			JOIN FETCH le.transaction t
			JOIN FETCH le.wallet w
			WHERE le.id = :id
			""")
	Optional<LedgerEntry> findByIdWithDetails(@Param("id") Long entityId);

	@Query(""" 
			SELECT le FROM LedgerEntry le
			JOIN FETCH le.transaction t
			JOIN FETCH le.wallet w
			WHERE t.referenceNumber = :referenceNumber
			ORDER BY le.id ASC
			""")
	List<LedgerEntry> findByTransactionReferenceWithDetails(@Param("referenceNumber") String referenceNumber);

	@Query(
            value = """
                    SELECT le FROM LedgerEntry le
                    JOIN FETCH le.transaction t
                    JOIN FETCH le.wallet w
                    WHERE (:walletId IS NULL OR w.id = :walletId)
                      AND (:transactionId IS NULL OR t.id = :transactionId)
                      AND (:referenceNumber IS NULL OR t.referenceNumber = :referenceNumber)
                      AND (:entryType IS NULL OR le.entryType = :entryType)
                      AND (:from IS NULL OR le.createdAt >= :from)
                      AND (:to IS NULL OR le.createdAt <= :to)
                    """,
            countQuery = """
                    SELECT COUNT(le) FROM LedgerEntry le
                    WHERE (:walletId IS NULL OR le.wallet.id = :walletId)
                      AND (:transactionId IS NULL OR le.transaction.id = :transactionId)
                      AND (:referenceNumber IS NULL OR le.transaction.referenceNumber = :referenceNumber)
                      AND (:entryType IS NULL OR le.entryType = :entryType)
                      AND (:from IS NULL OR le.createdAt >= :from)
                      AND (:to IS NULL OR le.createdAt <= :to)
                    """)	
	Page<LedgerEntry> findAllFilteredForAdmin(
            @Param("walletId") Long walletId,
            @Param("transactionId") Long transactionId,
            @Param("referenceNumber") String referenceNumber,
            @Param("entryType") LedgerEntryType entryType,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

	@Query(
			value = """
					SELECT le FROM LedgerEntry le
					JOIN FETCH le.transaction t
					JOIN FETCH le.wallet w
					WHERE w.owner.id = :userId
					""",
			countQuery = """
					SELECT COUNT(le) FROM LedgerEntry le
					WHERE le.wallet.owner.id = :userId
					""")
	Page<LedgerEntry> findAllByWalletOwnerIdForAdmin(
			@Param("userId") Long userId,
			Pageable pageable);
}
