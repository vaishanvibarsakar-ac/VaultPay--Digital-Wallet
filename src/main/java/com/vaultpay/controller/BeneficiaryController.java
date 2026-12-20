
package com.vaultpay.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vaultpay.dto.BeneficiaryResponseDTO;
import com.vaultpay.dto.BeneficiaryRequest;
import com.vaultpay.security.CustomUserDetails;
import com.vaultpay.service.BeneficiaryService;
import com.vaultpay.service.WalletService;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

//@RestController
@Controller
//@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;
    private final WalletService walletService;

    // Add Beneficiary
    @ResponseBody
    @PostMapping("/api/beneficiaries")
    public ResponseEntity<BeneficiaryResponseDTO> addBeneficiary(
    		 @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam Long recipientUserId,
            @RequestParam String beneficiaryName,
            @RequestParam(required = false) String accountReference) {
    	Long userId = userDetails.getUserId();
        BeneficiaryResponseDTO response =
                beneficiaryService.addBeneficiary(
                        userId,
                        recipientUserId,
                        beneficiaryName,
                        accountReference
                );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get Beneficiary List
    @ResponseBody
    @GetMapping("/api/beneficiaries/")
    public ResponseEntity<List<BeneficiaryResponseDTO>> getMyBeneficiaries(
    		 @AuthenticationPrincipal CustomUserDetails userDetails) {
    	 Long userId = userDetails.getUserId();
        List<BeneficiaryResponseDTO> beneficiaries =
                beneficiaryService.getMyBeneficiaries(userId);

        return ResponseEntity.ok(beneficiaries);
    }

    // Delete Beneficiary
    @ResponseBody
    @DeleteMapping("/api/beneficiaries/{beneficiaryId}")
    public ResponseEntity<String> deleteBeneficiary(
            @PathVariable Long beneficiaryId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
    	Long userId = userDetails.getUserId();
        beneficiaryService.deleteBeneficiary(beneficiaryId, userId);

        return ResponseEntity.ok("Beneficiary deleted successfully");
    }
 // Show Add Beneficiary Page
    @GetMapping("/beneficiaries/add")
 public String showAddBeneficiaryPage(
         @AuthenticationPrincipal CustomUserDetails userDetails,
         Model model) {
     Long userId = userDetails.getUserId();
     model.addAttribute("userId", userId);
     model.addAttribute("wallet", walletService.getWalletDetails(userId));
     if (!model.containsAttribute("beneficiaryRequest")) {
         model.addAttribute("beneficiaryRequest", new BeneficiaryRequest());
     }

        return "beneficiaries/add";
    }
    
    // Add Beneficiary using Thymeleaf
    @PostMapping("/beneficiaries/add")
    public String addBeneficiaryFromPage(
    		 @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("beneficiaryRequest") BeneficiaryRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
    	 Long userId = userDetails.getUserId();
        if (bindingResult.hasErrors()) {
            model.addAttribute("userId", userId);
            model.addAttribute("wallet", walletService.getWalletDetails(userId));
            return "beneficiaries/add";
        }
        try {
            beneficiaryService.addBeneficiary(
                    userId,
                    request.getRecipientUserId(),
                    request.getBeneficiaryName(),
                    request.getAccountReference()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Beneficiary added successfully!"
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/beneficiaries/add";
    }
    // Show Beneficiary List Page
    @GetMapping("/beneficiaries/list")
    public String showBeneficiaryList(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {
    	Long userId = userDetails.getUserId();
        List<BeneficiaryResponseDTO> beneficiaries =
                beneficiaryService.getMyBeneficiaries(userId);

        model.addAttribute("beneficiaries", beneficiaries);
        model.addAttribute("userId", userId);
        model.addAttribute("wallet", walletService.getWalletDetails(userId));

        return "beneficiaries/list";
    }
    
 // Delete Beneficiary using Thymeleaf
    @PostMapping("/beneficiaries/delete/{beneficiaryId}")
    public String deleteBeneficiaryFromPage(
            @PathVariable Long beneficiaryId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes) {
    	 Long userId = userDetails.getUserId();

        try {

            beneficiaryService.deleteBeneficiary(beneficiaryId, userId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Beneficiary deleted successfully!"
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/beneficiaries/list";
    }
    
    
    
    
    
    
}
