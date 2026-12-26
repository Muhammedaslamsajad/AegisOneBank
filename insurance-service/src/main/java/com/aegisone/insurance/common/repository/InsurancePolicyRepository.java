package com.aegisone.insurance.common.repository;

import com.aegisone.insurance.common.entity.InsurancePolicy;
import com.aegisone.insurance.common.entity.PolicyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InsurancePolicyRepository extends JpaRepository<InsurancePolicy, UUID> {

    boolean existsByPolicyNumber(String policyNumber);

    @Query("""
            SELECT p FROM InsurancePolicy p
            WHERE (:customerId IS NULL OR p.customerId = :customerId)
              AND (:accountId IS NULL OR p.accountId = :accountId)
              AND (:status IS NULL OR p.status = :status)
            ORDER BY p.createdAt DESC
            """)
    List<InsurancePolicy> findByFilters(
            @Param("customerId") String customerId,
            @Param("accountId") UUID accountId,
            @Param("status") PolicyStatus status
    );
}
