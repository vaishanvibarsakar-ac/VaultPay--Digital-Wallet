
package com.vaultpay.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;
import com.vaultpay.service.WalletService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/wallet")
@RequiredArgsConstructor
public class WalletPageController {

    private final WalletService walletService;

    // 1. Wallet Dashboard
    @GetMapping("/dashboard/{userId}")
    public String showDashboard(
            @PathVariable Long userId,
            Model model) {

        WalletResponse wallet =
                walletService.getWalletDetails(userId);

        model.addAttribute("wallet", wallet);
        model.addAttribute("userId", userId);

        return "wallet/wallet-dashboard";
    }

    // 2. Wallet Balance
    @GetMapping("/balance/{userId}")
    public String showBalance(
            @PathVariable Long userId,
            Model model) {

        WalletResponse wallet =
                walletService.getWalletBalance(userId);

        model.addAttribute("wallet", wallet);
        model.addAttribute("userId", userId);

        return "wallet/wallet-balance";
    }

    // 3. Specific Wallet Details
    @GetMapping("/details/{userId}/{walletId}")
    public String showDetails(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            Model model) {

        WalletResponse wallet =
                walletService.getWalletById(userId, walletId);

        model.addAttribute("wallet", wallet);
        model.addAttribute("userId", userId);
        model.addAttribute("walletId", walletId);

        return "wallet/wallet-details";
    }

    // 4. Display Add Money Page
    @GetMapping("/add-money/{userId}/{walletId}")
    public String showAddMoneyPage(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            Model model) {

        WalletResponse wallet =
                walletService.getWalletById(userId, walletId);

        model.addAttribute("wallet", wallet);
        model.addAttribute("userId", userId);
        model.addAttribute("walletId", walletId);

        return "wallet/add-money";
    }

    // 5. Process Add Money Request
    @PostMapping("/add-money/{userId}/{walletId}")
    public String addMoney(
            @PathVariable Long userId,
            @PathVariable Long walletId,
            @RequestParam BigDecimal amount,
            RedirectAttributes redirectAttributes) {

        try {

            TopUpRequest request = new TopUpRequest();
            request.setAmount(amount);

            walletService.topUpWallet(
                    userId,
                    walletId,
                    request
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Money added successfully!");

            return "redirect:/wallet/dashboard/" + userId;

        } catch (RuntimeException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage());

            return "redirect:/wallet/add-money/"
                    + userId + "/" + walletId;
        }
    }
}
