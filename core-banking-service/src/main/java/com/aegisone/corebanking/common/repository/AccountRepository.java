package com.aegisone.corebanking.common.repository;

import com.aegisone.corebanking.common.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {

    List<Account> findByCustomerId(String customerId);

    boolean existsByAccountNumber(String accountNumber);
}
