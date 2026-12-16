
package com.vaultpay.entity;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "idempotency_records")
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
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "transaction_id",
        nullable = false,
        unique = true
    )
    private Transaction transaction;

    @Column(name = "idempotency_key",
            nullable = false, unique = true, length = 150)
    private String idempotencyKey;

    @Column(name = "request_status", nullable = false, length = 30)
    private String requestStatus;

}
