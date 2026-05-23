package com.reembolso360.repository;

import com.reembolso360.entity.ReimbursementRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReimbursementRequestRepository extends JpaRepository<ReimbursementRequest, UUID> {

    @Override
    @EntityGraph(attributePaths = "requester")
    Optional<ReimbursementRequest> findById(UUID id);

    @Override
    @EntityGraph(attributePaths = "requester")
    List<ReimbursementRequest> findAll();

    @EntityGraph(attributePaths = "requester")
    List<ReimbursementRequest> findByRequesterIdOrderByCreatedAtDesc(UUID requesterId);

    @EntityGraph(attributePaths = "requester")
    List<ReimbursementRequest> findAllByOrderByCreatedAtDesc();
}
