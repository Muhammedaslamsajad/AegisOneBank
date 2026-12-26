package com.aegisone.insurance.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "insurance_products",
        indexes = {
                @Index(name = "idx_insurance_products_code", columnList = "product_code", unique = true),
                @Index(name = "idx_insurance_products_category", columnList = "category")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "product_code", nullable = false, unique = true, length = 40)
    private String productCode;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private InsuranceCategory category;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "min_coverage_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal minCoverageAmount;

    @Column(name = "max_coverage_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal maxCoverageAmount;

    @Column(name = "min_deductible", nullable = false, precision = 19, scale = 2)
    private BigDecimal minDeductible;

    @Column(name = "max_deductible", nullable = false, precision = 19, scale = 2)
    private BigDecimal maxDeductible;

    @Column(name = "base_annual_rate", nullable = false, precision = 10, scale = 4)
    private BigDecimal baseAnnualRate;

    @Column(name = "term_months_default", nullable = false)
    private Integer termMonthsDefault;

    @Column(name = "active", nullable = false)
    private boolean active;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
