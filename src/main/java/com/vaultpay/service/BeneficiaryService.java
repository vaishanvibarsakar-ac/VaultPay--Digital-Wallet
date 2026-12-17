
package com.vaultpay.service;

import java.util.List;

import com.vaultpay.dto.BeneficiaryResponseDTO;

public interface BeneficiaryService {

    BeneficiaryResponseDTO addBeneficiary(
            Long userId,
            Long recipientUserId,
            String beneficiaryName,
            String accountReference
    );

    List<BeneficiaryResponseDTO> getMyBeneficiaries(Long userId);

    void deleteBeneficiary(Long beneficiaryId, Long userId);
}
