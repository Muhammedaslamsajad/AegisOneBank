package com.aegisone.insurance.api.listproducts.service.impl;

import com.aegisone.insurance.api.listproducts.dto.InsuranceProductSummaryResponse;
import com.aegisone.insurance.api.listproducts.helper.ListProductsHelper;
import com.aegisone.insurance.common.entity.InsuranceCategory;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.repository.InsuranceProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListProductsServiceImplTest {

    @Mock
    private InsuranceProductRepository insuranceProductRepository;

    private ListProductsServiceImpl listProductsService;

    @BeforeEach
    void setUp() {
        listProductsService = new ListProductsServiceImpl(insuranceProductRepository, new ListProductsHelper());
    }

    @Test
    void listProducts_ByCategoryAndActive_CallsFilteredRepository() {
        InsuranceProduct product = InsuranceProduct.builder()
                .id(UUID.randomUUID())
                .productCode("LIFE-TERM-01")
                .category(InsuranceCategory.LIFE)
                .active(true)
                .build();

        when(insuranceProductRepository.findByCategoryAndActive(InsuranceCategory.LIFE, true))
                .thenReturn(List.of(product));

        List<InsuranceProductSummaryResponse> result = listProductsService.listProducts(InsuranceCategory.LIFE, true);

        assertEquals(1, result.size());
        verify(insuranceProductRepository).findByCategoryAndActive(InsuranceCategory.LIFE, true);
    }
}
