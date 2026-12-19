
package com.vaultpay.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vaultpay.dto.BeneficiaryResponseDTO;
import com.vaultpay.service.BeneficiaryService;

import lombok.RequiredArgsConstructor;

//@RestController
@Controller
//@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    // Add Beneficiary
    @ResponseBody
    @PostMapping("/api/beneficiaries")
    public ResponseEntity<BeneficiaryResponseDTO> addBeneficiary(
            @RequestParam Long userId,
            @RequestParam Long recipientUserId,
            @RequestParam String beneficiaryName,
            @RequestParam(required = false) String accountReference) {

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
    @GetMapping("/api/beneficiaries/{userId}")
    public ResponseEntity<List<BeneficiaryResponseDTO>> getMyBeneficiaries(
            @PathVariable Long userId) {

        List<BeneficiaryResponseDTO> beneficiaries =
                beneficiaryService.getMyBeneficiaries(userId);

        return ResponseEntity.ok(beneficiaries);
    }

    // Delete Beneficiary
    @ResponseBody
    @DeleteMapping("/api/beneficiaries/{beneficiaryId}")
    public ResponseEntity<String> deleteBeneficiary(
            @PathVariable Long beneficiaryId,
            @RequestParam Long userId) {

        beneficiaryService.deleteBeneficiary(beneficiaryId, userId);

        return ResponseEntity.ok("Beneficiary deleted successfully");
    }
 // Show Add Beneficiary Page
    @GetMapping("/beneficiaries/add")
    public String showAddBeneficiaryPage() {

        return "beneficiaries/add";
    }
    
    // Add Beneficiary using Thymeleaf
    @PostMapping("/beneficiaries/add")
    public String addBeneficiaryFromPage(
            @RequestParam Long userId,
            @RequestParam Long recipientUserId,
            @RequestParam String beneficiaryName,
            @RequestParam(required = false) String accountReference,
            RedirectAttributes redirectAttributes) {

        try {
            beneficiaryService.addBeneficiary(
                    userId,
                    recipientUserId,
                    beneficiaryName,
                    accountReference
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
    @GetMapping("/beneficiaries/list/{userId}")
    public String showBeneficiaryList(
            @PathVariable Long userId,
            Model model) {

        List<BeneficiaryResponseDTO> beneficiaries =
                beneficiaryService.getMyBeneficiaries(userId);

        model.addAttribute("beneficiaries", beneficiaries);
        model.addAttribute("userId", userId);

        return "beneficiaries/list";
    }
    
 // Delete Beneficiary using Thymeleaf
    @PostMapping("/beneficiaries/delete/{beneficiaryId}")
    public String deleteBeneficiaryFromPage(
            @PathVariable Long beneficiaryId,
            @RequestParam Long userId,
            RedirectAttributes redirectAttributes) {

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

        return "redirect:/beneficiaries/list/" + userId;
    }
    
    
    
    
    
    
}
