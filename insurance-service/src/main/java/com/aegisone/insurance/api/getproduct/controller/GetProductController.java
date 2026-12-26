package com.aegisone.insurance.api.getproduct.controller;

import com.aegisone.insurance.api.getproduct.dto.InsuranceProductResponse;
import com.aegisone.insurance.api.getproduct.service.GetProductService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(InsuranceConstants.PRODUCTS_API_PATH)
@RequiredArgsConstructor
public class GetProductController {

    private final GetProductService getProductService;

    @GetMapping("/{productId}")
    public ResponseEntity<InsuranceProductResponse> getProduct(@PathVariable UUID productId) {
        return ResponseEntity.ok(getProductService.getProductById(productId));
    }
}
