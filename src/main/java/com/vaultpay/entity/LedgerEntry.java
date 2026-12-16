
package com.vaultpay.entity;

import java.math.BigDecimal;
<<<<<<< HEAD
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
=======

import jakarta.persistence.*;

>>>>>>> origin/main
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ledger_entries")
@Getter
<<<<<<< HEAD
@Table(name = "ledger_entries")
public class LedgerEntry extends BaseEntity{
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "transaction_id", nullable = false)
	private Transaction transaction;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "wallet_id", nullable = false)
	private Wallet wallet;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, updatable = false)
	private LedgerEntryType entryType;
	
	@Column(nullable = false, precision = 19, scale = 4, updatable = false)
	private BigDecimal amount;
	
	@Column(nullable = false, precision = 19, scale = 4, updatable = false)
	private BigDecimal balanceAfter;
	
	
	public LedgerEntry(
            Transaction transaction,
            Wallet wallet,
            LedgerEntryType entryType,
            BigDecimal amount,
            BigDecimal balanceAfter) {
		
        this.transaction = Objects.requireNonNull(transaction, "transaction must not be null");
        this.wallet = Objects.requireNonNull(wallet, "wallet must not be null");
        this.entryType = Objects.requireNonNull(entryType, "entryType must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(balanceAfter, "balanceAfter must not be null");

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        if (balanceAfter.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("balanceAfter must not be negative");
        }

        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }
	
=======
@Setter
@NoArgsConstructor
public class LedgerEntry extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LedgerEntryType entryType;

    @Column(nullable = false, precision = 19, scale = 4,
            updatable = false)
    private BigDecimal amount;

    @Column(nullable = false, precision = 19, scale = 4,
            updatable = false)
    private BigDecimal balanceAfter;
>>>>>>> origin/main
}
