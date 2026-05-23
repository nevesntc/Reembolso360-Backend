package com.reembolso360.mapper;

import com.reembolso360.dto.payment.PaymentOrderResponse;
import com.reembolso360.entity.PaymentOrder;
import org.springframework.stereotype.Component;

@Component
public class PaymentOrderMapper {

    public PaymentOrderResponse toResponse(PaymentOrder paymentOrder) {
        return new PaymentOrderResponse(
                paymentOrder.getId(),
                paymentOrder.getReimbursementRequest().getId(),
                paymentOrder.getAmount(),
                paymentOrder.getPaymentMethod(),
                paymentOrder.getStatus(),
                paymentOrder.getPaidAt(),
                paymentOrder.getCreatedAt()
        );
    }
}
