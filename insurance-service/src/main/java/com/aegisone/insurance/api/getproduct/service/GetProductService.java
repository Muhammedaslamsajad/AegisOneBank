package com.aegisone.insurance.api.getproduct.service;

import com.aegisone.insurance.api.getproduct.dto.InsuranceProductResponse;

import java.util.UUID;

public interface GetProductService {

    InsuranceProductResponse getProductById(UUID productId);
}
