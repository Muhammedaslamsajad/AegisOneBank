package com.aegisone.insurance.api.listproducts.service;

import com.aegisone.insurance.api.listproducts.dto.InsuranceProductSummaryResponse;
import com.aegisone.insurance.common.entity.InsuranceCategory;

import java.util.List;

public interface ListProductsService {

    List<InsuranceProductSummaryResponse> listProducts(InsuranceCategory category, Boolean active);
}
