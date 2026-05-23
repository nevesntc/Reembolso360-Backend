package com.reembolso360.repository;

import com.reembolso360.entity.ApprovalHistory;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, UUID> {

    @EntityGraph(attributePaths = "actor")
    List<ApprovalHistory> findByReimbursementRequestIdOrderByCreatedAtDesc(UUID reimbursementRequestId);
}
