
package com.vaultpay.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
    name = "beneficiaries",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_user_recipient",
            columnNames = {
                "user_id",
                "recipient_user_id"
            }
        )
    }
)
@AttributeOverride(
    name = "id",
    column = @Column(name = "beneficiary_id")
)
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"user", "recipientUser"})
public class Beneficiary extends BaseEntity {

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_user_id", nullable = false)
    private User recipientUser;

    @Column(nullable = false, length = 100)
    private String beneficiaryName;

    @Column(length = 100)
    private String accountReference;
}
