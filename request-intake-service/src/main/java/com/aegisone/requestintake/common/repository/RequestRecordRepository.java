package com.aegisone.requestintake.common.repository;

import com.aegisone.requestintake.common.entity.RequestRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RequestRecordRepository extends JpaRepository<RequestRecord, UUID> {

    Optional<RequestRecord> findByRequestId(String requestId);

    Optional<RequestRecord> findByIdempotencyKey(String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);
}
