
package com.vaultpay.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WalletResponse {

    private Long walletId;

    private Long userId;

    private BigDecimal balance;

    private String currency;

    private String status;

    private LocalDateTime createdAt;
}
