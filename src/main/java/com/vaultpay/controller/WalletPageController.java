
package com.vaultpay.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;
import com.vaultpay.dto.ShareWalletRequest;
import com.vaultpay.dto.UpdateWalletStatusRequest;
import com.vaultpay.dto.UpdateWalletPermissionRequest;
import com.vaultpay.entity.WalletAccess;
import com.vaultpay.security.CustomUserDetails;
import com.vaultpay.service.TransactionService;
import com.vaultpay.service.WalletService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/wallet")
@RequiredArgsConstructor
public class WalletPageController {

    private final WalletService walletService;
    private final TransactionService transactionService;

    // 1. Wallet Dashboard
    @GetMapping("/dashboard/{userId}")
    public String showDashboard(
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        WalletResponse wallet = walletService.getWalletDetails(requesterId);

        model.addAttribute("userId", requesterId);
        model.addAttribute("wallet", wallet);
        model.addAttribute(
                "transactions",
                transactionService.getRecentWalletTransactions(wallet.getWalletId()));

        return "dashboard";
    }

    // 2. Wallet Balance
    @GetMapping("/balance/{userId}")
    public String showBalance(
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        WalletResponse wallet = walletService.getWalletBalance(requesterId);

        model.addAttribute("userId", requesterId);
        model.addAttribute("wallet", wallet);

        return "balance";
    }

    // 3. Wallet Details
    @GetMapping("/details/{userId}/{walletId}")
    public String showDetails(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        WalletResponse wallet =
                walletService.getWalletById(requesterId, walletId);

        model.addAttribute("userId", requesterId);
        model.addAttribute("wallet", wallet);
        model.addAttribute("isOwner", wallet.getUserId().equals(requesterId));

        return "details";
    }

    // 4. Display Add Money Page
    @GetMapping("/add-money/{userId}/{walletId}")
    public String showAddMoneyPage(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        WalletResponse wallet =
                walletService.getWalletById(requesterId, walletId);

        model.addAttribute("userId", requesterId);
        model.addAttribute("wallet", wallet);
        model.addAttribute("topUpRequest", new TopUpRequest());

        return "add-money";
    }

    // 5. Process Add Money Request
    @PostMapping("/top-up/{userId}/{walletId}")
    public String addMoney(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("topUpRequest") TopUpRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        if (bindingResult.hasErrors()) {
            WalletResponse wallet =
                    walletService.getWalletById(requesterId, walletId);

            model.addAttribute("userId", requesterId);
            model.addAttribute("wallet", wallet);
            return "add-money";
        }

        try {
            walletService.topUpWallet(requesterId, walletId, request);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Money added successfully!");

            return "redirect:/wallet/dashboard/" + requesterId;

        } catch (RuntimeException ex) {
            model.addAttribute("userId", requesterId);
            model.addAttribute("wallet",
                    walletService.getWalletById(requesterId, walletId));
            model.addAttribute("errorMessage", ex.getMessage());

            return "add-money";
        }
    }

    // 6. Display Wallet Status Management Page
    @GetMapping("/status/{userId}/{walletId}")
    public String showStatusPage(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        model.addAttribute("userId", requesterId);
        model.addAttribute("wallet",
                walletService.getWalletById(requesterId, walletId));
        model.addAttribute("statusRequest",
                new UpdateWalletStatusRequest());

        return "wallet-status";
    }

    // 7. Update Wallet Status
    @PostMapping("/status/{userId}/{walletId}")
    public String updateStatus(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("statusRequest")
            UpdateWalletStatusRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        if (bindingResult.hasErrors()) {
            model.addAttribute("userId", requesterId);
            model.addAttribute("wallet",
                    walletService.getWalletById(requesterId, walletId));
            return "wallet-status";
        }

        try {
            walletService.updateWalletStatus(requesterId, walletId, request);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Wallet status updated successfully!");

            return "redirect:/wallet/details/" + requesterId + "/" + walletId;

        } catch (RuntimeException ex) {
            model.addAttribute("userId", requesterId);
            model.addAttribute("wallet",
                    walletService.getWalletById(requesterId, walletId));
            model.addAttribute("errorMessage", ex.getMessage());
            return "wallet-status";
        }
    }

    // 8. Display Shared Wallet Members
    @GetMapping("/shared-members/{userId}/{walletId}")
    public String showSharedMembers(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        WalletResponse wallet =
                walletService.getWalletById(requesterId, walletId);

        java.util.List<WalletAccess> members =
                walletService.getSharedWalletMembers(requesterId, walletId);

        model.addAttribute("userId", requesterId);
        model.addAttribute("wallet", wallet);
        model.addAttribute("members", members);
        model.addAttribute("isOwner", wallet.getUserId().equals(requesterId));

        return "shared-members";
    }

    // 9. Update Shared Member Permission
    @PostMapping("/permission/{userId}/{walletId}/{targetUserId}")
    public String updatePermission(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @PathVariable Long targetUserId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("permissionRequest")
            UpdateWalletPermissionRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        try {
            if (bindingResult.hasErrors()) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "Please select a valid permission.");

                return "redirect:/wallet/shared-members/"
                        + requesterId + "/" + walletId;
            }

            walletService.updateSharedWalletPermission(
                    requesterId, walletId, targetUserId, request);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Member permission updated successfully!");

        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage());
        }

        return "redirect:/wallet/shared-members/" + requesterId + "/" + walletId;
    }

    
 // Display Share Wallet Page
    @GetMapping("/share/{userId}/{walletId}")
    public String showShareWalletPage(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        WalletResponse wallet =
                walletService.getWalletById(requesterId, walletId);

        model.addAttribute("userId", requesterId);
        model.addAttribute("wallet", wallet);
        model.addAttribute("shareRequest", new ShareWalletRequest());

        return "share-wallet";
    }
    
    // 10. Share Wallet with Another User
    @PostMapping("/share/{userId}/{walletId}")
    public String shareWallet(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("shareRequest")
            ShareWalletRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        try {
            if (bindingResult.hasErrors()) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "Please provide a valid user and permission.");

                return "redirect:/wallet/details/" + requesterId + "/" + walletId;
            }

            walletService.shareWallet(requesterId, walletId, request);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Wallet invitation created successfully!");

        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage());
        }

        return "redirect:/wallet/details/" + requesterId + "/" + walletId;
    }

    // 11. Accept Shared Wallet Invitation
    @PostMapping("/accept/{userId}/{walletId}")
    public String acceptInvitation(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        try {
            walletService.acceptWalletInvitation(requesterId, walletId);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Wallet invitation accepted!");

        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage());
        }

        return "redirect:/wallet/details/" + requesterId + "/" + walletId;
    }

    // 12. Revoke Shared Wallet Access
    @PostMapping("/revoke/{userId}/{walletId}/{targetUserId}")
    public String revokeAccess(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @PathVariable Long targetUserId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        try {
            walletService.revokeWalletAccess(
                    requesterId, walletId, targetUserId);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Wallet access revoked successfully!");

        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage());
        }

        return "redirect:/wallet/shared-members/" + requesterId + "/" + walletId;
    }
    
    
    
    @GetMapping("/invitations/{userId}")
    public String showPendingWalletInvitations(
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Long requesterId = requireOwnUserId(userId, userDetails);
        model.addAttribute("userId", requesterId);

        model.addAttribute("invitations",
                walletService.getPendingWalletInvitations(requesterId));

        return "wallet-invitations";
    }

    private Long requireOwnUserId(
            Long requestedUserId,
            CustomUserDetails userDetails) {

        if (userDetails == null || !userDetails.getUserId().equals(requestedUserId)) {
            throw new AccessDeniedException("Access denied");
        }

        return userDetails.getUserId();
    }
}
