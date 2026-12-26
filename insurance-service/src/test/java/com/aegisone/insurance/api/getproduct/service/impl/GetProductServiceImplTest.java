package com.aegisone.insurance.api.getproduct.service.impl;

import com.aegisone.insurance.api.getproduct.helper.GetProductHelper;
import com.aegisone.insurance.common.exception.ProductNotFoundException;
import com.aegisone.insurance.common.repository.InsuranceProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetProductServiceImplTest {

    @Mock
    private InsuranceProductRepository insuranceProductRepository;

    private GetProductServiceImpl getProductService;

    @BeforeEach
    void setUp() {
        getProductService = new GetProductServiceImpl(insuranceProductRepository, new GetProductHelper());
    }

    @Test
    void getProductById_NotFound_ThrowsProductNotFoundException() {
        UUID productId = UUID.randomUUID();
        when(insuranceProductRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> getProductService.getProductById(productId));
    }
}
