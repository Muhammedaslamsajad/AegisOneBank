package com.aegisone.insurance.common.repository;

import com.aegisone.insurance.common.entity.InsuranceCategory;
import com.aegisone.insurance.common.entity.InsuranceProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InsuranceProductRepository extends JpaRepository<InsuranceProduct, UUID> {

    List<InsuranceProduct> findByCategory(InsuranceCategory category);

    List<InsuranceProduct> findByActive(boolean active);

    List<InsuranceProduct> findByCategoryAndActive(InsuranceCategory category, boolean active);
}
