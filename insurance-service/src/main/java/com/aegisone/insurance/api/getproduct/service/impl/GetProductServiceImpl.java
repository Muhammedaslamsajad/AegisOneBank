package com.aegisone.insurance.api.getproduct.service.impl;

import com.aegisone.insurance.api.getproduct.dto.InsuranceProductResponse;
import com.aegisone.insurance.api.getproduct.helper.GetProductHelper;
import com.aegisone.insurance.api.getproduct.service.GetProductService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.exception.ProductNotFoundException;
import com.aegisone.insurance.common.repository.InsuranceProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetProductServiceImpl implements GetProductService {

    private final InsuranceProductRepository insuranceProductRepository;
    private final GetProductHelper getProductHelper;

    @Override
    @Transactional(readOnly = true)
    public InsuranceProductResponse getProductById(UUID productId) {
        InsuranceProduct product = insuranceProductRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(InsuranceConstants.MSG_PRODUCT_NOT_FOUND + productId));
        return getProductHelper.toResponse(product);
    }
}
