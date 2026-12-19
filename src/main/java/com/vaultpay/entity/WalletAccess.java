
package com.vaultpay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "wallet_access",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_user_wallet",
            columnNames = {"user_id", "wallet_id"}
        )
    }
)
@AttributeOverride(
	    name = "id",
	    column = @Column(name = "access_id")
	)
@Getter
@Setter
@NoArgsConstructor
public class WalletAccess extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Permission permission;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccessStatus accessStatus = AccessStatus.PENDING;

    public WalletAccess(User user, Wallet wallet, Permission permission) {
        this.user = user;
        this.wallet = wallet;
        this.permission = permission;
        this.accessStatus = AccessStatus.PENDING;
    }
}
