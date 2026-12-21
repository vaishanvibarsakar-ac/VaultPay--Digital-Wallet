
package com.vaultpay.service.impl;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vaultpay.dto.TransactionResponseDTO;
import com.vaultpay.entity.AccessStatus;
import com.vaultpay.entity.IdempotencyRecord;
import com.vaultpay.entity.LedgerEntry;
import com.vaultpay.entity.Permission;
import com.vaultpay.entity.RequestStatus;
import com.vaultpay.entity.Transaction;
import com.vaultpay.entity.TransactionStatus;
import com.vaultpay.entity.TransactionType;
import com.vaultpay.entity.Wallet;
import com.vaultpay.entity.WalletStatus;
import com.vaultpay.repository.BeneficiaryRepository;
import com.vaultpay.repository.IdempotencyRecordRepository;
import com.vaultpay.repository.TransactionRepository;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.repository.WalletAccessRepository;
import com.vaultpay.repository.WalletRepository;
import com.vaultpay.service.LedgerService;
import com.vaultpay.service.TransactionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final WalletAccessRepository walletAccessRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final UserRepository userRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final LedgerService ledgerService;

    @Override
    @Transactional
    public TransactionResponseDTO transferMoney(
            Long userId,
            Long sourceWalletId,
            Long recipientUserId,
            BigDecimal amount,
            String idempotencyKey) {

        // 1. Validate input
        if (userId == null || sourceWalletId == null || recipientUserId == null) {
            throw new IllegalArgumentException(
                    "User and wallet details are required");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Transfer amount must be greater than zero");
        }

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency key is required");
        }

        // 2. Check users
        var sender = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Sender user not found"));

        userRepository.findById(recipientUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Recipient user not found"));

        if (userId.equals(recipientUserId)) {
            throw new IllegalArgumentException(
                    "Cannot transfer money to yourself");
        }

        // 3. Generate request hash
        String requestHash = generateRequestHash(
                userId, sourceWalletId, recipientUserId, amount);

        // 4. Check idempotency record
        IdempotencyRecord existingRecord =
                idempotencyRecordRepository
                        .findByUser_IdAndIdempotencyKey(userId, idempotencyKey)
                        .orElse(null);

        if (existingRecord != null) {

            if (!existingRecord.getRequestHash().equals(requestHash)) {
                throw new IllegalArgumentException(
                        "Idempotency key already used with different request");
            }

            if (existingRecord.getRequestStatus() == RequestStatus.SUCCESS) {

                if (existingRecord.getTransaction() == null) {
                    throw new IllegalStateException(
                            "Transaction record not found");
                }

                return convertToDTO(existingRecord.getTransaction());
            }

            if (existingRecord.getRequestStatus() == RequestStatus.PROCESSING) {
                throw new IllegalArgumentException(
                        "Transfer is already processing");
            }

            throw new IllegalArgumentException(
                    "Previous transfer failed. Please use a new idempotency key");
        }

        // 5. Find and lock sender wallet
        Wallet sourceWallet = walletRepository
                .findAccessibleWalletByIdForUpdate(
                        sourceWalletId, userId, AccessStatus.ACTIVE)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Sender wallet not found or access denied"));

        // 6. Check wallet status
        if (sourceWallet.getStatus() != WalletStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Sender wallet is not active");
        }

        // 7. Check transfer permission
        boolean isOwner = sourceWallet.getOwner().getId().equals(userId);

        if (!isOwner) {

            var walletAccess = walletAccessRepository
                    .findByWallet_IdAndUser_IdAndAccessStatus(
                            sourceWalletId, userId, AccessStatus.ACTIVE)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Active wallet access not found"));

            if (walletAccess.getPermission() != Permission.TRANSFER) {
                throw new IllegalArgumentException(
                        "You do not have permission to transfer from this wallet");
            }
        }

        // 8. Check beneficiary
        boolean isBeneficiary = beneficiaryRepository
                .existsByUser_IdAndRecipientUser_Id(
                        userId, recipientUserId);

        if (!isBeneficiary) {
            throw new IllegalArgumentException(
                    "Recipient is not in your beneficiary list");
        }

        // 9. Find receiver wallet
        Wallet destinationWallet = walletRepository
                .findFirstByOwner_Id(recipientUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Receiver wallet not found"));

        if (destinationWallet.getStatus() != WalletStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Receiver wallet is not active");
        }

        if (sourceWallet.getId().equals(destinationWallet.getId())) {
            throw new IllegalArgumentException(
                    "Source and destination wallets cannot be same");
        }

        if (!sourceWallet.getCurrency().equals(destinationWallet.getCurrency())) {
            throw new IllegalArgumentException(
                    "Wallet currencies do not match");
        }

        // 10. Check sufficient balance
        BigDecimal senderBalance = sourceWallet.getBalance();

        if (senderBalance.compareTo(amount) < 0) {
            throw new IllegalArgumentException(
                    "Insufficient wallet balance");
        }

        // 11. Create idempotency record
        IdempotencyRecord idempotencyRecord = new IdempotencyRecord();

        idempotencyRecord.setUser(sender);
        idempotencyRecord.setIdempotencyKey(idempotencyKey);
        idempotencyRecord.setRequestHash(requestHash);
        idempotencyRecord.setRequestStatus(RequestStatus.PROCESSING);

        idempotencyRecordRepository.saveAndFlush(idempotencyRecord);

        // 12. Create transaction
        Transaction transaction = new Transaction();

        transaction.setUser(sender);
        transaction.setSourceWallet(sourceWallet);
        transaction.setDestinationWallet(destinationWallet);
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setAmount(amount);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setReferenceNumber(UUID.randomUUID().toString());
        transaction.setDescription("Wallet to wallet transfer");

        transactionRepository.save(transaction);

        // 13. Calculate balances
        BigDecimal senderBalanceAfter = senderBalance.subtract(amount);

        BigDecimal receiverBalanceAfter =
                destinationWallet.getBalance().add(amount);

        // 14. Update wallet balances
        sourceWallet.setBalance(senderBalanceAfter);
        destinationWallet.setBalance(receiverBalanceAfter);

        walletRepository.save(sourceWallet);
        walletRepository.save(destinationWallet);

        // 15. Create DEBIT ledger entry
        LedgerEntry debitEntry = ledgerService.recordDebit(
                transaction,
                sourceWallet,
                amount,
                senderBalanceAfter);

        // 16. Create CREDIT ledger entry
        LedgerEntry creditEntry = ledgerService.recordCredit(
                transaction,
                destinationWallet,
                amount,
                receiverBalanceAfter);

        // 17. Mark transaction successful
        transaction.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.save(transaction);

        // 18. Update idempotency record
        idempotencyRecord.setTransaction(transaction);
        idempotencyRecord.setRequestStatus(RequestStatus.SUCCESS);

        idempotencyRecordRepository.save(idempotencyRecord);

        // 19. Return DTO
        return convertToDTO(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> getMyTransactions(Long userId) {

        return transactionRepository
                .findByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> getWalletTransactions(Long walletId) {

        return transactionRepository
                .findBySourceWallet_IdOrderByCreatedAtDesc(walletId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> getRecentWalletTransactions(Long walletId) {
        return transactionRepository
                .findTop5BySourceWallet_IdOrDestinationWallet_IdOrderByCreatedAtDesc(
                        walletId, walletId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Convert Transaction Entity into DTO
    private TransactionResponseDTO convertToDTO(Transaction transaction) {

        TransactionResponseDTO dto = new TransactionResponseDTO();

        dto.setTransactionId(transaction.getId());
        dto.setUserId(transaction.getUser().getId());

        dto.setSourceWalletId(
                transaction.getSourceWallet().getId());

        if (transaction.getDestinationWallet() != null) {
            dto.setDestinationWalletId(
                    transaction.getDestinationWallet().getId());
        }

        dto.setTransactionType(transaction.getTransactionType());
        dto.setAmount(transaction.getAmount());
        dto.setStatus(transaction.getStatus());
        dto.setReferenceNumber(transaction.getReferenceNumber());
        dto.setDescription(transaction.getDescription());
        dto.setCreatedAt(transaction.getCreatedAt());

        return dto;
    }

    private String generateRequestHash(
            Long userId,
            Long sourceWalletId,
            Long recipientUserId,
            BigDecimal amount) {

        try {
            String requestData = userId + "|" +
                    sourceWalletId + "|" +
                    recipientUserId + "|" +
                    amount.stripTrailingZeros().toPlainString();

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    requestData.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Unable to generate request hash", e);
        }
    }
}
