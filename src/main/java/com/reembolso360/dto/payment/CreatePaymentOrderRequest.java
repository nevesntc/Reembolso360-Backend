package com.reembolso360.dto.payment;

import com.reembolso360.entity.enums.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Criação de ordem de pagamento")
public record CreatePaymentOrderRequest(
        @Schema(example = "PIX")
        @NotNull
        PaymentMethod paymentMethod
) {
}
