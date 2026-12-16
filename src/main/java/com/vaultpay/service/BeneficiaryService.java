package com.vaultpay.service;

import java.util.List;

import com.vaultpay.entity.Beneficiary;

public interface BeneficiaryService {

    Beneficiary addBeneficiary(
            Long userId,
            Long recipientUserId,
            String beneficiaryName,
            String accountReference
    );

    List<Beneficiary> getMyBeneficiaries(Long userId);

    void deleteBeneficiary(Long beneficiaryId, Long userId);
}