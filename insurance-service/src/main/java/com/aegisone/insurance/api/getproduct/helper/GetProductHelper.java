package com.aegisone.insurance.api.getproduct.helper;

import com.aegisone.insurance.api.getproduct.dto.InsuranceProductResponse;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import org.springframework.stereotype.Component;

@Component
public class GetProductHelper {

    public InsuranceProductResponse toResponse(InsuranceProduct product) {
        return InsuranceProductResponse.builder()
                .id(product.getId())
                .productCode(product.getProductCode())
                .name(product.getName())
                .category(product.getCategory())
                .description(product.getDescription())
                .minCoverageAmount(product.getMinCoverageAmount())
                .maxCoverageAmount(product.getMaxCoverageAmount())
                .minDeductible(product.getMinDeductible())
                .maxDeductible(product.getMaxDeductible())
                .baseAnnualRate(product.getBaseAnnualRate())
                .termMonthsDefault(product.getTermMonthsDefault())
                .active(product.isActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
