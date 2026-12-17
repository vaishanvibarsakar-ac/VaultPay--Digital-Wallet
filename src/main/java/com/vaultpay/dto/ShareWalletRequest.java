
package com.vaultpay.dto;

import com.vaultpay.entity.Permission;

import jakarta.validation.constraints.NotNull;

public class ShareWalletRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Permission is required")
    private Permission permission;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Permission getPermission() {
        return permission;
    }

    public void setPermission(Permission permission) {
        this.permission = permission;
    }
}
