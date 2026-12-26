package com.aegisone.insurance.common.seed;

import com.aegisone.insurance.common.entity.InsuranceCategory;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import com.aegisone.insurance.common.repository.InsuranceProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class InsuranceProductSeeder implements CommandLineRunner {

    private final InsuranceProductRepository insuranceProductRepository;

    @Override
    public void run(String... args) {
        if (insuranceProductRepository.count() > 0) {
            return;
        }

        List<InsuranceProduct> products = List.of(
                InsuranceProduct.builder()
                        .productCode("LIFE-TERM-01")
                        .name("Aegis Term Life Shield")
                        .category(InsuranceCategory.LIFE)
                        .description("Comprehensive term life protection with flexible coverage tiers.")
                        .minCoverageAmount(new BigDecimal("50000.00"))
                        .maxCoverageAmount(new BigDecimal("1000000.00"))
                        .minDeductible(new BigDecimal("0.00"))
                        .maxDeductible(new BigDecimal("5000.00"))
                        .baseAnnualRate(new BigDecimal("0.0120"))
                        .termMonthsDefault(12)
                        .active(true)
                        .build(),
                InsuranceProduct.builder()
                        .productCode("HLTH-CARE-01")
                        .name("Aegis Health Plus")
                        .category(InsuranceCategory.HEALTH)
                        .description("Hospitalization, surgical, and preventive medical coverage.")
                        .minCoverageAmount(new BigDecimal("10000.00"))
                        .maxCoverageAmount(new BigDecimal("500000.00"))
                        .minDeductible(new BigDecimal("250.00"))
                        .maxDeductible(new BigDecimal("10000.00"))
                        .baseAnnualRate(new BigDecimal("0.0350"))
                        .termMonthsDefault(12)
                        .active(true)
                        .build(),
                InsuranceProduct.builder()
                        .productCode("AUTO-PROT-01")
                        .name("Aegis Auto Comprehensive")
                        .category(InsuranceCategory.AUTO)
                        .description("Collision, theft, and third-party liability vehicle coverage.")
                        .minCoverageAmount(new BigDecimal("5000.00"))
                        .maxCoverageAmount(new BigDecimal("150000.00"))
                        .minDeductible(new BigDecimal("250.00"))
                        .maxDeductible(new BigDecimal("5000.00"))
                        .baseAnnualRate(new BigDecimal("0.0400"))
                        .termMonthsDefault(12)
                        .active(true)
                        .build(),
                InsuranceProduct.builder()
                        .productCode("HOME-SAFE-01")
                        .name("Aegis Home Guard")
                        .category(InsuranceCategory.HOME)
                        .description("Property structure and contents protection against fire and natural perils.")
                        .minCoverageAmount(new BigDecimal("25000.00"))
                        .maxCoverageAmount(new BigDecimal("750000.00"))
                        .minDeductible(new BigDecimal("500.00"))
                        .maxDeductible(new BigDecimal("15000.00"))
                        .baseAnnualRate(new BigDecimal("0.0180"))
                        .termMonthsDefault(12)
                        .active(true)
                        .build(),
                InsuranceProduct.builder()
                        .productCode("TRVL-GLOB-01")
                        .name("Aegis Global Travel Cover")
                        .category(InsuranceCategory.TRAVEL)
                        .description("International medical, trip cancellation, and baggage delay coverage.")
                        .minCoverageAmount(new BigDecimal("5000.00"))
                        .maxCoverageAmount(new BigDecimal("100000.00"))
                        .minDeductible(new BigDecimal("100.00"))
                        .maxDeductible(new BigDecimal("2000.00"))
                        .baseAnnualRate(new BigDecimal("0.0250"))
                        .termMonthsDefault(6)
                        .active(true)
                        .build()
        );

        insuranceProductRepository.saveAll(products);
        log.info("Seeded {} initial insurance products.", products.size());
    }
}
