
package com.vaultpay.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.vaultpay.entity.TransactionStatus;
import com.vaultpay.entity.TransactionType;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponseDTO {

    private Long transactionId;

    private Long userId;

    private Long sourceWalletId;

    private Long destinationWalletId;

    private TransactionType transactionType;

    private BigDecimal amount;

    private TransactionStatus status;

    private String referenceNumber;

    private String description;

    private LocalDateTime createdAt;
}
