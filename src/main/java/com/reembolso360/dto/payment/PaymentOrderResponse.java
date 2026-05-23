package com.reembolso360.dto.payment;

import com.reembolso360.entity.enums.PaymentMethod;
import com.reembolso360.entity.enums.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Ordem de pagamento")
public record PaymentOrderResponse(
        UUID id,
        UUID reimbursementRequestId,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        PaymentStatus status,
        LocalDateTime paidAt,
        LocalDateTime createdAt
) {
}
