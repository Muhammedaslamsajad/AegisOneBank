package com.aegisone.requestintake.common.repository;

import com.aegisone.requestintake.common.entity.RequestStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RequestStatusHistoryRepository extends JpaRepository<RequestStatusHistory, UUID> {

    List<RequestStatusHistory> findByRequestIdOrderByCreatedAtAsc(String requestId);
}
