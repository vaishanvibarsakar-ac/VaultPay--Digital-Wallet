
package com.vaultpay.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wallets")
@AttributeOverride(
    name = "id",
    column = @Column(name = "wallet_id")
)
@Getter
@Setter
@NoArgsConstructor
public class Wallet extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false, length = 10)
    private String currency = "INR";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WalletStatus status = WalletStatus.ACTIVE;

    @Version
    private Long version;

    @OneToMany(mappedBy = "wallet")
    private List<WalletAccess> walletAccesses = new ArrayList<>();

    @OneToMany(mappedBy = "sourceWallet")
    private List<Transaction> outgoingTransactions = new ArrayList<>();

    @OneToMany(mappedBy = "destinationWallet")
    private List<Transaction> incomingTransactions = new ArrayList<>();

    @OneToMany(mappedBy = "wallet")
    private List<LedgerEntry> ledgerEntries = new ArrayList<>();

}
