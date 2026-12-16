
package com.vaultpay.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.vaultpay.entity.Beneficiary;
import com.vaultpay.entity.User;
import com.vaultpay.repository.BeneficiaryRepository;
import com.vaultpay.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class BeneficiaryServiceImpl implements BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final UserRepository userRepository;

    @Override
    public Beneficiary addBeneficiary(
            Long userId,
            Long recipientUserId,
            String beneficiaryName,
            String accountReference) {

        // Check whether user is adding himself as beneficiary
        if (userId.equals(recipientUserId)) {
            throw new RuntimeException(
                    "You cannot add yourself as beneficiary");
        }

        // Find owner user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Find recipient user
        User recipientUser = userRepository.findById(recipientUserId)
                .orElseThrow(() -> new RuntimeException("Recipient user not found"));

        // Check duplicate beneficiary
        boolean exists = beneficiaryRepository
                .existsByUser_UserIdAndRecipientUser_UserId(
                        userId, recipientUserId);

        if (exists) {
            throw new RuntimeException("Beneficiary already exists");
        }

        // Create beneficiary
        Beneficiary beneficiary = new Beneficiary();

        beneficiary.setUser(user);
        beneficiary.setRecipientUser(recipientUser);
        beneficiary.setBeneficiaryName(beneficiaryName);
        beneficiary.setAccountReference(accountReference);

        return beneficiaryRepository.save(beneficiary);
    }

    @Override
    public List<Beneficiary> getMyBeneficiaries(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        return beneficiaryRepository.findByUser_UserId(userId);
    }

    @Override
    public void deleteBeneficiary(Long beneficiaryId, Long userId) {

        Beneficiary beneficiary = beneficiaryRepository
                .findByBeneficiaryIdAndUser_UserId(beneficiaryId, userId)
                .orElseThrow(() -> new RuntimeException(
                        "Beneficiary not found"));

        beneficiaryRepository.delete(beneficiary);
    }
}
