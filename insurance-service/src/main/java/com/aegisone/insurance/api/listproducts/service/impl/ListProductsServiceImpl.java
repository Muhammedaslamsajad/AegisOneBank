package com.aegisone.insurance.api.listproducts.service.impl;

import com.aegisone.insurance.api.listproducts.dto.InsuranceProductSummaryResponse;
import com.aegisone.insurance.api.listproducts.helper.ListProductsHelper;
import com.aegisone.insurance.api.listproducts.service.ListProductsService;
import com.aegisone.insurance.common.entity.InsuranceCategory;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.repository.InsuranceProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListProductsServiceImpl implements ListProductsService {

    private final InsuranceProductRepository insuranceProductRepository;
    private final ListProductsHelper listProductsHelper;

    @Override
    @Transactional(readOnly = true)
    public List<InsuranceProductSummaryResponse> listProducts(InsuranceCategory category, Boolean active) {
        List<InsuranceProduct> products;
        if (category != null && active != null) {
            products = insuranceProductRepository.findByCategoryAndActive(category, active);
        } else if (category != null) {
            products = insuranceProductRepository.findByCategory(category);
        } else if (active != null) {
            products = insuranceProductRepository.findByActive(active);
        } else {
            products = insuranceProductRepository.findAll();
        }
        return listProductsHelper.toResponseList(products);
    }
}
