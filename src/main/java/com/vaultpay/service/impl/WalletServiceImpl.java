
package com.vaultpay.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vaultpay.dto.ShareWalletRequest;
import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;
import com.vaultpay.dto.UpdateWalletCurrencyRequest;
import com.vaultpay.dto.UpdateWalletStatusRequest;
import com.vaultpay.dto.UpdateWalletPermissionRequest;

import com.vaultpay.entity.AccessStatus;
import com.vaultpay.entity.Permission;
import com.vaultpay.entity.Role;
import com.vaultpay.entity.Transaction;
import com.vaultpay.entity.TransactionStatus;
import com.vaultpay.entity.TransactionType;
import com.vaultpay.entity.User;
import com.vaultpay.entity.Wallet;
import com.vaultpay.entity.WalletAccess;
import com.vaultpay.entity.WalletStatus;
import com.vaultpay.repository.TransactionRepository;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.repository.WalletAccessRepository;
import com.vaultpay.repository.WalletRepository;
import com.vaultpay.service.LedgerService;
import com.vaultpay.service.WalletService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final WalletAccessRepository walletAccessRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerService ledgerService;

    // 1. Create wallet for primary owner
    @Override
    public WalletResponse createWallet(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (user.getRole() != Role.CUSTOMER) {
            throw new RuntimeException(
                    "Only customers can create wallets");
        }

        if (walletRepository.existsByOwner_Id(userId)) {
            throw new RuntimeException(
                    "Wallet already exists");
        }

        Wallet wallet = new Wallet();
        wallet.setOwner(user);
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setCurrency("INR");
        wallet.setStatus(WalletStatus.ACTIVE);

        return convertToResponse(walletRepository.save(wallet));
    }

    // 2. Get first accessible wallet balance
    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletBalance(Long userId) {

        Wallet wallet = getFirstAccessibleWallet(userId);

        return convertToResponse(wallet);
    }

    // 3. Get first accessible wallet details
    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletDetails(Long userId) {

        Wallet wallet = getFirstAccessibleWallet(userId);

        return convertToResponse(wallet);
    }

    // 4. Get all accessible wallets
    @Override
    @Transactional(readOnly = true)
    public List<WalletResponse> getAccessibleWallets(Long userId) {

        List<Wallet> wallets =
                walletRepository.findAccessibleWallets(
                        userId, AccessStatus.ACTIVE);

        return wallets.stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WalletResponse> getTransferableWallets(Long userId) {
        return walletRepository.findAccessibleWallets(userId, AccessStatus.ACTIVE)
                .stream()
                .filter(wallet -> wallet.getStatus() == WalletStatus.ACTIVE)
                .filter(wallet -> wallet.getOwner().getId().equals(userId)
                        || walletAccessRepository
                                .findByWallet_IdAndUser_IdAndAccessStatus(
                                        wallet.getId(), userId, AccessStatus.ACTIVE)
                                .map(access -> access.getPermission() == Permission.TRANSFER)
                                .orElse(false))
                .map(this::convertToResponse)
                .toList();
    }

    // 5. Get a particular accessible wallet
    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletById(
            Long userId, Long walletId) {

        Wallet wallet =
                walletRepository.findAccessibleWalletById(
                        walletId, userId, AccessStatus.ACTIVE)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Wallet not found or access denied"));

        return convertToResponse(wallet);
    }

    // 6. Add money to wallet
    @Override
    public WalletResponse topUpWallet(
            Long userId,
            Long walletId,
            TopUpRequest request) {

        if (request == null || request.getAmount() == null) {
            throw new RuntimeException(
                    "Top-up amount is required");
        }

        BigDecimal amount = request.getAmount();

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "Top-up amount must be greater than zero");
        }

        Wallet wallet =
                walletRepository.findAccessibleWalletByIdForUpdate(
                        walletId, userId, AccessStatus.ACTIVE)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Wallet not found or access denied"));

        if (wallet.getStatus() != WalletStatus.ACTIVE) {
            throw new RuntimeException("Wallet is not active");
        }

        if (!hasTopUpPermission(userId, wallet)) {
            throw new RuntimeException(
                    "You do not have permission to add money to this wallet");
        }
        
        User user = userRepository.findById(userId).orElseThrow(()-> new RuntimeException("User not found"));
        
        BigDecimal balanceAfter = wallet.getBalance().add(amount);
        
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setSourceWallet(wallet);
        transaction.setTransactionType(TransactionType.TOP_UP);
        transaction.setAmount(amount);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setReferenceNumber(UUID.randomUUID().toString());
        transaction.setDescription(request.getDescription());
        
        transactionRepository.save(transaction);
        
        wallet.setBalance(balanceAfter);
        Wallet updatedWallet = walletRepository.save(wallet);
        
        ledgerService.recordCredit(transaction, wallet, amount, balanceAfter);
        
        transaction.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.save(transaction);
        
        return convertToResponse(updatedWallet);
    }

    // 7. Check owner or active shared-user top-up permission
    private boolean hasTopUpPermission(
            Long userId, Wallet wallet) {

        if (wallet.getOwner().getId().equals(userId)) {
            return true;
        }

        WalletAccess access =
                walletAccessRepository
                        .findByWallet_IdAndUser_IdAndAccessStatus(
                                wallet.getId(),
                                userId,
                                AccessStatus.ACTIVE)
                        .orElse(null);

        return access != null
                && access.getPermission() == Permission.TOP_UP;
    }

    // 8. Share wallet with another customer
    @Override
    public void shareWallet(
            Long ownerId,
            Long walletId,
            ShareWalletRequest request) {

        if (request == null
                || request.getUserId() == null
                || request.getPermission() == null) {

            throw new RuntimeException(
                    "User ID and permission are required");
        }

        Wallet wallet = walletRepository
                .findByIdAndOwner_Id(walletId, ownerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Only the primary owner can share this wallet"));

        if (wallet.getStatus() != WalletStatus.ACTIVE) {
            throw new RuntimeException("Wallet is not active");
        }

        Long targetUserId = request.getUserId();

        if (ownerId.equals(targetUserId)) {
            throw new RuntimeException(
                    "You cannot share your wallet with yourself");
        }

        if (request.getPermission() == Permission.OWNER) {
            throw new RuntimeException(
                    "OWNER permission cannot be assigned to a shared user");
        }

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User to share with was not found"));

        if (targetUser.getRole() != Role.CUSTOMER) {
            throw new RuntimeException(
                    "Wallet can only be shared with customers");
        }

        WalletAccess existingAccess =
                walletAccessRepository
                        .findByWallet_IdAndUser_Id(
                                walletId, targetUserId)
                        .orElse(null);

        if (existingAccess != null) {

            if (existingAccess.getAccessStatus()
                    == AccessStatus.ACTIVE) {

                throw new RuntimeException(
                        "This user already has active wallet access");
            }

            existingAccess.setPermission(request.getPermission());
            existingAccess.setAccessStatus(AccessStatus.PENDING);

            walletAccessRepository.save(existingAccess);

        } else {

            WalletAccess access = new WalletAccess();

            access.setWallet(wallet);
            access.setUser(targetUser);
            access.setPermission(request.getPermission());
            access.setAccessStatus(AccessStatus.PENDING);

            walletAccessRepository.save(access);
        }
    }

    
    
    @Override
    @Transactional(readOnly = true)
    public List<WalletAccess> getPendingWalletInvitations(Long userId) {
        return walletAccessRepository.findByUser_IdAndAccessStatus(
                userId, AccessStatus.PENDING);
    }
    
    
    // 9. Accept wallet-sharing invitation
    @Override
    public void acceptWalletInvitation(
            Long userId, Long walletId) {

        WalletAccess access =
                walletAccessRepository
                        .findByWallet_IdAndUser_Id(
                                walletId, userId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Wallet invitation not found"));

        if (access.getAccessStatus() != AccessStatus.PENDING) {
            throw new RuntimeException(
                    "No pending invitation found for this wallet");
        }

        if (access.getWallet().getStatus()
                != WalletStatus.ACTIVE) {

            throw new RuntimeException("Wallet is not active");
        }

        access.setAccessStatus(AccessStatus.ACTIVE);

        walletAccessRepository.save(access);
    }

    // 10. Revoke shared user's access
    @Override
    public void revokeWalletAccess(
            Long ownerId,
            Long walletId,
            Long targetUserId) {

        walletRepository.findByIdAndOwner_Id(walletId, ownerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Only the primary owner can revoke access"));

        WalletAccess access =
                walletAccessRepository
                        .findByWallet_IdAndUser_Id(
                                walletId, targetUserId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Wallet access record not found"));

        if (access.getAccessStatus() == AccessStatus.REVOKED) {
            throw new RuntimeException(
                    "Wallet access is already revoked");
        }

        access.setAccessStatus(AccessStatus.REVOKED);

        walletAccessRepository.save(access);
    }

    // 11. Update wallet currency - primary owner only
    @Override
    public WalletResponse updateWalletCurrency(
            Long ownerId,
            Long walletId,
            UpdateWalletCurrencyRequest request) {

        if (request == null || request.getCurrency() == null
                || request.getCurrency().isBlank()) {

            throw new RuntimeException("Currency is required");
        }

        Wallet wallet = walletRepository
                .findByIdAndOwner_Id(walletId, ownerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Only the primary owner can update currency"));

        if (wallet.getStatus() != WalletStatus.ACTIVE) {
            throw new RuntimeException(
                    "Only an active wallet can change currency");
        }

        if (wallet.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new RuntimeException(
                    "Currency cannot be changed while wallet balance is non-zero");
        }

        String currency =
                request.getCurrency().trim().toUpperCase();

        if (!List.of("INR", "USD", "EUR", "GBP")
                .contains(currency)) {

            throw new RuntimeException("Unsupported currency");
        }

        wallet.setCurrency(currency);

        return convertToResponse(walletRepository.save(wallet));
    }

    // 12. Update wallet status - primary owner only
    @Override
    public WalletResponse updateWalletStatus(
            Long ownerId,
            Long walletId,
            UpdateWalletStatusRequest request) {

        if (request == null || request.getStatus() == null) {
            throw new RuntimeException(
                    "Wallet status is required");
        }

        Wallet wallet = walletRepository
                .findByIdAndOwner_Id(walletId, ownerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Only the primary owner can update wallet status"));

        wallet.setStatus(request.getStatus());

        return convertToResponse(walletRepository.save(wallet));
    }

    // 13. Get active shared wallet members for the owner or an active member
    @Override
    @Transactional(readOnly = true)
    public List<WalletAccess> getSharedWalletMembers(
            Long requesterId, Long walletId) {

        walletRepository.findAccessibleWalletById(
                walletId, requesterId, AccessStatus.ACTIVE)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Wallet not found or access denied"));

        return walletAccessRepository
                .findByWallet_IdAndAccessStatus(
                        walletId, AccessStatus.ACTIVE);
    }

    // 14. Update shared member permission
    @Override
    public void updateSharedWalletPermission(
            Long ownerId,
            Long walletId,
            Long targetUserId,
            UpdateWalletPermissionRequest request) {

        if (request == null || request.getPermission() == null) {
            throw new RuntimeException(
                    "Permission is required");
        }

        walletRepository.findByIdAndOwner_Id(walletId, ownerId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Only the primary owner can update permissions"));

        if (ownerId.equals(targetUserId)) {
            throw new RuntimeException(
                    "You cannot change the primary owner's permission");
        }

        if (request.getPermission() == Permission.OWNER) {
            throw new RuntimeException(
                    "OWNER permission cannot be assigned to a shared user");
        }

        WalletAccess access =
                walletAccessRepository
                        .findByWallet_IdAndUser_IdAndAccessStatus(
                                walletId,
                                targetUserId,
                                AccessStatus.ACTIVE)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Active shared wallet member not found"));

        access.setPermission(request.getPermission());

        walletAccessRepository.save(access);
    }

    // 15. Find first accessible wallet
    private Wallet getFirstAccessibleWallet(Long userId) {

        List<Wallet> wallets =
                walletRepository.findAccessibleWallets(
                        userId, AccessStatus.ACTIVE);

        if (wallets.isEmpty()) {
            throw new RuntimeException(
                    "No accessible wallet found");
        }

        return wallets.get(0);
    }

    // 16. Convert Wallet entity to response DTO
    private WalletResponse convertToResponse(Wallet wallet) {

        return new WalletResponse(
                wallet.getId(),
                wallet.getOwner().getId(),
                wallet.getBalance(),
                wallet.getCurrency(),
                wallet.getStatus().name(),
                wallet.getCreatedAt()
        );
    }
}
