package com.reembolso360.repository;

import com.reembolso360.entity.Receipt;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceiptRepository extends JpaRepository<Receipt, UUID> {

    @Override
    @EntityGraph(attributePaths = {"reimbursementRequest", "reimbursementRequest.requester"})
    Optional<Receipt> findById(UUID id);

    @EntityGraph(attributePaths = "reimbursementRequest")
    List<Receipt> findByReimbursementRequestIdOrderByUploadedAtDesc(UUID reimbursementRequestId);

    boolean existsByReimbursementRequestId(UUID reimbursementRequestId);
}
