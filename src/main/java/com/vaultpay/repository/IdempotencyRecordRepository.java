
package com.vaultpay.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vaultpay.entity.IdempotencyRecord;

@Repository
public interface IdempotencyRecordRepository
        extends JpaRepository<IdempotencyRecord, Long> {

    // Find record using idempotency key
    Optional<IdempotencyRecord> findByIdempotencyKey(
            String idempotencyKey);

    // Check whether idempotency key already exists
    boolean existsByUser_IdAndIdempotencyKey(
            Long userId, String idempotencyKey);
    // Find records of a particular user
    Optional<IdempotencyRecord> findByUser_IdAndIdempotencyKey(
            Long userId, String idempotencyKey);
}
