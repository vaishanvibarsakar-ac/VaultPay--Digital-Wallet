
package com.vaultpay.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vaultpay.dto.BeneficiaryResponseDTO;
import com.vaultpay.entity.Beneficiary;
import com.vaultpay.entity.User;
import com.vaultpay.repository.BeneficiaryRepository;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.service.BeneficiaryService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class BeneficiaryServiceImpl implements BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final UserRepository userRepository;

    @Override
    public BeneficiaryResponseDTO addBeneficiary(
            Long userId,
            Long recipientUserId,
            String beneficiaryName,
            String accountReference) {

        if (userId == null || recipientUserId == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }

        if (userId.equals(recipientUserId)) {
            throw new IllegalArgumentException(
                    "You cannot add yourself as a beneficiary");
        }

        if (beneficiaryName == null || beneficiaryName.isBlank()) {
            throw new IllegalArgumentException(
                    "Beneficiary name cannot be empty");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        User recipientUser = userRepository.findById(recipientUserId)
                .orElseThrow(() -> new IllegalArgumentException("Recipient user not found"));

        if (beneficiaryRepository.existsByUser_IdAndRecipientUser_Id(
                userId, recipientUserId)) {
            throw new IllegalArgumentException("Beneficiary already exists");
        }

        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setUser(user);
        beneficiary.setRecipientUser(recipientUser);
        beneficiary.setBeneficiaryName(beneficiaryName);
        beneficiary.setAccountReference(accountReference);

        Beneficiary savedBeneficiary = beneficiaryRepository.save(beneficiary);

        return convertToDTO(savedBeneficiary);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponseDTO> getMyBeneficiaries(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found");
        }

        return beneficiaryRepository.findByUser_Id(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    public void deleteBeneficiary(Long beneficiaryId, Long userId) {

        if (beneficiaryId == null || userId == null) {
            throw new IllegalArgumentException("IDs cannot be null");
        }

        Beneficiary beneficiary =
                beneficiaryRepository.findByIdAndUser_Id(beneficiaryId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Beneficiary not found or access denied"));

        beneficiaryRepository.delete(beneficiary);
    }

    private BeneficiaryResponseDTO convertToDTO(Beneficiary beneficiary) {

        BeneficiaryResponseDTO dto = new BeneficiaryResponseDTO();

        dto.setBeneficiaryId(beneficiary.getId());
        dto.setRecipientUserId(beneficiary.getRecipientUser().getId());
        dto.setBeneficiaryName(beneficiary.getBeneficiaryName());
        dto.setAccountReference(beneficiary.getAccountReference());

        return dto;
    }
}
