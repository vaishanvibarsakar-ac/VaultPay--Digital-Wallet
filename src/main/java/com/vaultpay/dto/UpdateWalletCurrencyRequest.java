
package com.vaultpay.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateWalletCurrencyRequest {

    @NotBlank(message = "Currency is required")
    @Pattern(
        regexp = "INR|USD|EUR|GBP",
        message = "Supported currencies are INR, USD, EUR and GBP"
    )
    private String currency;

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
