
package com.vaultpay.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vaultpay.entity.Beneficiary;

@Repository
public interface BeneficiaryRepository
        extends JpaRepository<Beneficiary, Long> {

    // Find all beneficiaries added by a particular user
    List<Beneficiary> findByUser_UserId(Long userId);

    // Check whether beneficiary already exists
    boolean existsByUser_UserIdAndRecipientUser_UserId(
            Long userId, Long recipientUserId);

    // Find a beneficiary belonging to a particular user
    Optional<Beneficiary> findByBeneficiaryIdAndUser_UserId(
            Long beneficiaryId, Long userId);
}
