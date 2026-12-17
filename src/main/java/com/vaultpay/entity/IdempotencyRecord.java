package com.vaultpay.entity;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "idempotency_records",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_user_idempotency_key",
            columnNames = {"user_id", "idempotency_key"}
        )
    }
)
@AttributeOverride(
    name = "id",
    column = @Column(name = "idempotency_id")
)
@Getter
@Setter
@NoArgsConstructor
public class IdempotencyRecord extends BaseEntity {

    // User who initiated the request
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Associated transaction
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id")
    private Transaction transaction;

    @Column(
        name = "idempotency_key",
        nullable = false,
        length = 150
    )
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestStatus requestStatus = RequestStatus.PROCESSING;

    @Column(nullable = false, length = 64)
    private String requestHash;
}