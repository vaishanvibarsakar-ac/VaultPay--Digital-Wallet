
package com.vaultpay.controller;

import java.util.Collections;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;
import com.vaultpay.dto.ShareWalletRequest;
import com.vaultpay.dto.UpdateWalletCurrencyRequest;
import com.vaultpay.dto.UpdateWalletStatusRequest;
import com.vaultpay.dto.UpdateWalletPermissionRequest;
import com.vaultpay.entity.WalletAccess;
import com.vaultpay.service.WalletService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/wallet")
@RequiredArgsConstructor
public class WalletPageController {

    private final WalletService walletService;

    // 1. Wallet Dashboard
    @GetMapping("/dashboard/{userId}")
    public String showDashboard(
            @PathVariable Long userId, Model model) {

        WalletResponse wallet = walletService.getWalletDetails(userId);

        model.addAttribute("userId", userId);
        model.addAttribute("wallet", wallet);
        model.addAttribute("transactions", Collections.emptyList());

        return "dashboard";
    }

    // 2. Wallet Balance
    @GetMapping("/balance/{userId}")
    public String showBalance(
            @PathVariable Long userId, Model model) {

        WalletResponse wallet = walletService.getWalletBalance(userId);

        model.addAttribute("userId", userId);
        model.addAttribute("wallet", wallet);

        return "balance";
    }

    // 3. Wallet Details
    @GetMapping("/details/{userId}/{walletId}")
    public String showDetails(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            Model model) {

        WalletResponse wallet =
                walletService.getWalletById(userId, walletId);

        model.addAttribute("userId", userId);
        model.addAttribute("wallet", wallet);

        return "details";
    }

    // 4. Display Add Money Page
    @GetMapping("/add-money/{userId}/{walletId}")
    public String showAddMoneyPage(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            Model model) {

        WalletResponse wallet =
                walletService.getWalletById(userId, walletId);

        model.addAttribute("userId", userId);
        model.addAttribute("wallet", wallet);
        model.addAttribute("topUpRequest", new TopUpRequest());

        return "add-money";
    }

    // 5. Process Add Money Request
    @PostMapping("/top-up/{userId}/{walletId}")
    public String addMoney(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @Valid @ModelAttribute("topUpRequest") TopUpRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            WalletResponse wallet =
                    walletService.getWalletById(userId, walletId);

            model.addAttribute("userId", userId);
            model.addAttribute("wallet", wallet);
            return "add-money";
        }

        try {
            walletService.topUpWallet(userId, walletId, request);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Money added successfully!");

            return "redirect:/wallet/dashboard/" + userId;

        } catch (RuntimeException ex) {
            model.addAttribute("userId", userId);
            model.addAttribute("wallet",
                    walletService.getWalletById(userId, walletId));
            model.addAttribute("errorMessage", ex.getMessage());

            return "add-money";
        }
    }

    // 6. Display Currency Management Page
    @GetMapping("/currency/{userId}/{walletId}")
    public String showCurrencyPage(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            Model model) {

        model.addAttribute("userId", userId);
        model.addAttribute("wallet",
                walletService.getWalletById(userId, walletId));
        model.addAttribute("currencyRequest",
                new UpdateWalletCurrencyRequest());

        return "wallet-currency";
    }

    // 7. Update Wallet Currency
    @PostMapping("/currency/{userId}/{walletId}")
    public String updateCurrency(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @Valid @ModelAttribute("currencyRequest")
            UpdateWalletCurrencyRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("userId", userId);
            model.addAttribute("wallet",
                    walletService.getWalletById(userId, walletId));
            return "wallet-currency";
        }

        try {
            walletService.updateWalletCurrency(userId, walletId, request);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Wallet currency updated successfully!");

            return "redirect:/wallet/details/" + userId + "/" + walletId;

        } catch (RuntimeException ex) {
            model.addAttribute("userId", userId);
            model.addAttribute("wallet",
                    walletService.getWalletById(userId, walletId));
            model.addAttribute("errorMessage", ex.getMessage());
            return "wallet-currency";
        }
    }

    // 8. Display Wallet Status Management Page
    @GetMapping("/status/{userId}/{walletId}")
    public String showStatusPage(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            Model model) {

        model.addAttribute("userId", userId);
        model.addAttribute("wallet",
                walletService.getWalletById(userId, walletId));
        model.addAttribute("statusRequest",
                new UpdateWalletStatusRequest());

        return "wallet-status";
    }

    // 9. Update Wallet Status
    @PostMapping("/status/{userId}/{walletId}")
    public String updateStatus(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @Valid @ModelAttribute("statusRequest")
            UpdateWalletStatusRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("userId", userId);
            model.addAttribute("wallet",
                    walletService.getWalletById(userId, walletId));
            return "wallet-status";
        }

        try {
            walletService.updateWalletStatus(userId, walletId, request);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Wallet status updated successfully!");

            return "redirect:/wallet/details/" + userId + "/" + walletId;

        } catch (RuntimeException ex) {
            model.addAttribute("userId", userId);
            model.addAttribute("wallet",
                    walletService.getWalletById(userId, walletId));
            model.addAttribute("errorMessage", ex.getMessage());
            return "wallet-status";
        }
    }

    // 10. Display Shared Wallet Members
    @GetMapping("/shared-members/{userId}/{walletId}")
    public String showSharedMembers(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            Model model) {

        WalletResponse wallet =
                walletService.getWalletById(userId, walletId);

        java.util.List<WalletAccess> members =
                walletService.getSharedWalletMembers(userId, walletId);

        model.addAttribute("userId", userId);
        model.addAttribute("wallet", wallet);
        model.addAttribute("members", members);

        return "shared-members";
    }

    // 11. Update Shared Member Permission
    @PostMapping("/permission/{userId}/{walletId}/{targetUserId}")
    public String updatePermission(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @PathVariable Long targetUserId,
            @Valid @ModelAttribute("permissionRequest")
            UpdateWalletPermissionRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        try {
            if (bindingResult.hasErrors()) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "Please select a valid permission.");

                return "redirect:/wallet/shared-members/"
                        + userId + "/" + walletId;
            }

            walletService.updateSharedWalletPermission(
                    userId, walletId, targetUserId, request);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Member permission updated successfully!");

        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage());
        }

        return "redirect:/wallet/shared-members/" + userId + "/" + walletId;
    }

    
 // Display Share Wallet Page
    @GetMapping("/share/{userId}/{walletId}")
    public String showShareWalletPage(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            Model model) {

        WalletResponse wallet =
                walletService.getWalletById(userId, walletId);

        model.addAttribute("userId", userId);
        model.addAttribute("wallet", wallet);
        model.addAttribute("shareRequest", new ShareWalletRequest());

        return "share-wallet";
    }
    
    // 12. Share Wallet with Another User
    @PostMapping("/share/{userId}/{walletId}")
    public String shareWallet(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @Valid @ModelAttribute("shareRequest")
            ShareWalletRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        try {
            if (bindingResult.hasErrors()) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "Please provide a valid user and permission.");

                return "redirect:/wallet/details/" + userId + "/" + walletId;
            }

            walletService.shareWallet(userId, walletId, request);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Wallet invitation created successfully!");

        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage());
        }

        return "redirect:/wallet/details/" + userId + "/" + walletId;
    }

    // 13. Accept Shared Wallet Invitation
    @PostMapping("/accept/{userId}/{walletId}")
    public String acceptInvitation(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            RedirectAttributes redirectAttributes) {

        try {
            walletService.acceptWalletInvitation(userId, walletId);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Wallet invitation accepted!");

        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage());
        }

        return "redirect:/wallet/details/" + userId + "/" + walletId;
    }

    // 14. Revoke Shared Wallet Access
    @PostMapping("/revoke/{userId}/{walletId}/{targetUserId}")
    public String revokeAccess(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @PathVariable Long targetUserId,
            RedirectAttributes redirectAttributes) {

        try {
            walletService.revokeWalletAccess(
                    userId, walletId, targetUserId);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Wallet access revoked successfully!");

        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage());
        }

        return "redirect:/wallet/shared-members/" + userId + "/" + walletId;
    }
    
    
    
    @GetMapping("/invitations/{userId}")
    public String showPendingWalletInvitations(
            @PathVariable Long userId,
            Model model) {

        model.addAttribute("userId", userId);

        model.addAttribute("invitations",
                walletService.getPendingWalletInvitations(userId));

        return "wallet-invitations";
    }
}
