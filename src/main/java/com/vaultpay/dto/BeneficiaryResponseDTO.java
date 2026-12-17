
package com.vaultpay.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class BeneficiaryResponseDTO {

    private Long beneficiaryId;
    private Long recipientUserId;
    private String beneficiaryName;
    private String accountReference;
}
