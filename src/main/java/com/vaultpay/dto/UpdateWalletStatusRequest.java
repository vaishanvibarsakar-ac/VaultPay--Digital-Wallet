
package com.vaultpay.dto;

import com.vaultpay.entity.WalletStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateWalletStatusRequest {

    @NotNull(message = "Wallet status is required")
    private WalletStatus status;

    public WalletStatus getStatus() {
        return status;
    }

    public void setStatus(WalletStatus status) {
        this.status = status;
    }
}
