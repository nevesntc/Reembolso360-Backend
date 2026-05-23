package com.reembolso360.dto.reimbursement;

import com.reembolso360.dto.user.UserResponse;
import com.reembolso360.entity.enums.ApprovalAction;
import com.reembolso360.entity.enums.ReimbursementStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Evento de auditoria da solicitação")
public record ApprovalHistoryResponse(
        UUID id,
        UserResponse actor,
        ApprovalAction action,
        ReimbursementStatus previousStatus,
        ReimbursementStatus newStatus,
        String comment,
        LocalDateTime createdAt
) {
}
