
package com.vaultpay.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wallets")
@Getter
@Setter
@NoArgsConstructor
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long walletId;

    // Wallet owner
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

    // Optimistic locking
    @Version
    private Long version;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Shared wallet access
    @OneToMany(mappedBy = "wallet")
    private List<WalletAccess> walletAccesses = new ArrayList<>();

    // Wallet transactions
    @OneToMany(mappedBy = "wallet")
    private List<Transaction> transactions = new ArrayList<>();

    // Wallet ledger entries
    @OneToMany(mappedBy = "wallet")
    private List<LedgerEntry> ledgerEntries = new ArrayList<>();

   
}
