package com.aegisone.insurance.api.listproducts.helper;

import com.aegisone.insurance.api.listproducts.dto.InsuranceProductSummaryResponse;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ListProductsHelper {

    public List<InsuranceProductSummaryResponse> toResponseList(List<InsuranceProduct> products) {
        return products.stream()
                .map(this::toSummaryResponse)
                .toList();
    }

    private InsuranceProductSummaryResponse toSummaryResponse(InsuranceProduct product) {
        return InsuranceProductSummaryResponse.builder()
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
                .build();
    }
}
