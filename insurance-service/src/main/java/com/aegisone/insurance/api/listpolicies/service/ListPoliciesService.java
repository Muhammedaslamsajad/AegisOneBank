package com.aegisone.insurance.api.listpolicies.service;

import com.aegisone.insurance.api.listpolicies.dto.PolicySummaryResponse;
import com.aegisone.insurance.common.entity.PolicyStatus;

import java.util.List;
import java.util.UUID;

public interface ListPoliciesService {

    List<PolicySummaryResponse> listPolicies(String customerId, UUID accountId, PolicyStatus status);
}
