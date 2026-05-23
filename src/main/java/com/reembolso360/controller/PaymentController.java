package com.reembolso360.controller;

import com.reembolso360.dto.payment.CreatePaymentOrderRequest;
import com.reembolso360.dto.payment.PaymentOrderResponse;
import com.reembolso360.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
@Tag(name = "Payments", description = "Ordens e conclusão de pagamentos")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/reimbursements/{id}/payment-order")
    @Operation(summary = "Gerar ordem de pagamento", description = "Cria ordem de pagamento para solicitação aprovada.")
    public ResponseEntity<PaymentOrderResponse> createPaymentOrder(
            @PathVariable UUID id,
            @Valid @RequestBody CreatePaymentOrderRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createPaymentOrder(id, request));
    }

    @PostMapping("/payment-orders/{id}/mark-as-paid")
    @Operation(summary = "Marcar como pago", description = "Conclui a ordem de pagamento e atualiza a solicitação para PAID.")
    public ResponseEntity<PaymentOrderResponse> markAsPaid(@PathVariable UUID id) {
        return ResponseEntity.ok(paymentService.markAsPaid(id));
    }

    @GetMapping("/payment-orders")
    @Operation(summary = "Listar ordens de pagamento", description = "Lista todas as ordens de pagamento registradas.")
    public ResponseEntity<List<PaymentOrderResponse>> findAll() {
        return ResponseEntity.ok(paymentService.findAll());
    }
}
