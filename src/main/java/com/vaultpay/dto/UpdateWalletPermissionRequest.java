
package com.vaultpay.dto;

import com.vaultpay.entity.Permission;
import jakarta.validation.constraints.NotNull;

public class UpdateWalletPermissionRequest {

    @NotNull(message = "Permission is required")
    private Permission permission;

    public Permission getPermission() {
        return permission;
    }

    public void setPermission(Permission permission) {
        this.permission = permission;
    }
}
