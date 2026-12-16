
package com.vaultpay.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vaultpay.entity.Beneficiary;
import com.vaultpay.service.BeneficiaryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    // Add Beneficiary
    @PostMapping
    public ResponseEntity<Beneficiary> addBeneficiary(
            @RequestParam Long userId,
            @RequestParam Long recipientUserId,
            @RequestParam String beneficiaryName,
            @RequestParam String accountReference) {

        Beneficiary beneficiary = beneficiaryService.addBeneficiary(
                userId,
                recipientUserId,
                beneficiaryName,
                accountReference
        );

        return new ResponseEntity<>(beneficiary, HttpStatus.CREATED);
    }

    // Get Beneficiary List
    @GetMapping("/{userId}")
    public ResponseEntity<List<Beneficiary>> getMyBeneficiaries(
            @PathVariable Long userId) {

        List<Beneficiary> beneficiaries =
                beneficiaryService.getMyBeneficiaries(userId);

        return ResponseEntity.ok(beneficiaries);
    }

    // Delete Beneficiary
    @DeleteMapping("/{beneficiaryId}")
    public ResponseEntity<String> deleteBeneficiary(
            @PathVariable Long beneficiaryId,
            @RequestParam Long userId) {

        beneficiaryService.deleteBeneficiary(beneficiaryId, userId);

        return ResponseEntity.ok("Beneficiary deleted successfully");
    }
}
