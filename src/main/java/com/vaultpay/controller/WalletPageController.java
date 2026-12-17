
package com.vaultpay.controller;

import java.util.Collections;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vaultpay.dto.TopUpRequest;
import com.vaultpay.dto.WalletResponse;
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
            @PathVariable Long userId,
            Model model) {

        WalletResponse wallet =
                walletService.getWalletDetails(userId);

        model.addAttribute("userId", userId);
        model.addAttribute("wallet", wallet);
        model.addAttribute("transactions", Collections.emptyList());

        return "dashboard";
    }

    // 2. Wallet Balance
    @GetMapping("/balance/{userId}")
    public String showBalance(
            @PathVariable Long userId,
            Model model) {

        WalletResponse wallet =
                walletService.getWalletBalance(userId);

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
            @Valid @ModelAttribute("topUpRequest")
            TopUpRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Validate form data
        if (bindingResult.hasErrors()) {

            WalletResponse wallet =
                    walletService.getWalletById(userId, walletId);

            model.addAttribute("userId", userId);
            model.addAttribute("wallet", wallet);
            model.addAttribute("topUpRequest", request);

            return "add-money";
        }

        try {

            // Add money to wallet
            walletService.topUpWallet(
                    userId,
                    walletId,
                    request
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Money added successfully!"
            );

            return "redirect:/wallet/dashboard/" + userId;

        } catch (RuntimeException ex) {

            WalletResponse wallet =
                    walletService.getWalletById(userId, walletId);

            model.addAttribute("userId", userId);
            model.addAttribute("wallet", wallet);
            model.addAttribute("errorMessage", ex.getMessage());

            return "add-money";
        }
    }
}
