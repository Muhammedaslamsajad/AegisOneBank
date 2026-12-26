package com.aegisone.creditcard.common.repository;

import com.aegisone.creditcard.common.entity.CreditCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CreditCardRepository extends JpaRepository<CreditCard, UUID> {

    List<CreditCard> findByCustomerId(String customerId);

    List<CreditCard> findByAccountId(UUID accountId);

    List<CreditCard> findByCustomerIdAndAccountId(String customerId, UUID accountId);
}
