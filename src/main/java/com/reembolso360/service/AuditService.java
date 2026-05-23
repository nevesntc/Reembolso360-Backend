package com.reembolso360.service;

import com.reembolso360.entity.ApprovalHistory;
import com.reembolso360.entity.ReimbursementRequest;
import com.reembolso360.entity.User;
import com.reembolso360.entity.enums.ApprovalAction;
import com.reembolso360.entity.enums.ReimbursementStatus;
import com.reembolso360.repository.ApprovalHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final ApprovalHistoryRepository approvalHistoryRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void register(
            ReimbursementRequest request,
            User actor,
            ApprovalAction action,
            ReimbursementStatus previousStatus,
            ReimbursementStatus newStatus,
            String comment
    ) {
        ApprovalHistory history = ApprovalHistory.builder()
                .reimbursementRequest(request)
                .actor(actor)
                .action(action)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .comment(comment)
                .build();

        approvalHistoryRepository.save(history);
    }
}
