package com.aegisone.requestintake.common.repository;

import com.aegisone.requestintake.common.entity.RequestValidationError;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RequestValidationErrorRepository extends JpaRepository<RequestValidationError, UUID> {

    List<RequestValidationError> findByRequestIdOrderByCreatedAtAsc(String requestId);
}
