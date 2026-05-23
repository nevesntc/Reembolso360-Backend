package com.reembolso360.dto.reimbursement;

import com.reembolso360.dto.user.UserResponse;
import com.reembolso360.entity.enums.ReimbursementCategory;
import com.reembolso360.entity.enums.ReimbursementStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Solicitação de reembolso")
public record ReimbursementResponse(
        UUID id,
        UserResponse requester,
        String title,
        String description,
        BigDecimal amount,
        ReimbursementCategory category,
        ReimbursementStatus status,
        LocalDate expenseDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
