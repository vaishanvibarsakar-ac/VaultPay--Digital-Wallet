
package com.vaultpay.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TopUpRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(
        value = "1.00",
        message = "Minimum top-up amount is Rs. 1"
    )
    @Digits(
        integer = 17,
        fraction = 2,
        message = "Only two decimal places are allowed"
    )
    private BigDecimal amount;

    @Size(max = 255, message = "Description cannot exceed 255 characters")
    private String description;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
