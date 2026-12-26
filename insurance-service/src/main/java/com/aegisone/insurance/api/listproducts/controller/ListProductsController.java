package com.aegisone.insurance.api.listproducts.controller;

import com.aegisone.insurance.api.listproducts.dto.InsuranceProductSummaryResponse;
import com.aegisone.insurance.api.listproducts.service.ListProductsService;
import com.aegisone.insurance.common.constant.InsuranceConstants;
import com.aegisone.insurance.common.entity.InsuranceCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(InsuranceConstants.PRODUCTS_API_PATH)
@RequiredArgsConstructor
public class ListProductsController {

    private final ListProductsService listProductsService;

    @GetMapping
    public ResponseEntity<List<InsuranceProductSummaryResponse>> listProducts(
            @RequestParam(required = false) InsuranceCategory category,
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(listProductsService.listProducts(category, active));
    }
}
