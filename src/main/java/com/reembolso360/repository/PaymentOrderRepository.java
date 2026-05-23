package com.reembolso360.repository;

import com.reembolso360.entity.PaymentOrder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, UUID> {

    @Override
    @EntityGraph(attributePaths = {"reimbursementRequest", "reimbursementRequest.requester"})
    Optional<PaymentOrder> findById(UUID id);

    @Override
    @EntityGraph(attributePaths = {"reimbursementRequest", "reimbursementRequest.requester"})
    List<PaymentOrder> findAll();

    @EntityGraph(attributePaths = {"reimbursementRequest", "reimbursementRequest.requester"})
    Optional<PaymentOrder> findByReimbursementRequestId(UUID reimbursementRequestId);
}
