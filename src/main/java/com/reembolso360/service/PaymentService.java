package com.reembolso360.service;

import com.reembolso360.dto.payment.CreatePaymentOrderRequest;
import com.reembolso360.dto.payment.PaymentOrderResponse;
import com.reembolso360.entity.PaymentOrder;
import com.reembolso360.entity.ReimbursementRequest;
import com.reembolso360.entity.User;
import com.reembolso360.entity.enums.ApprovalAction;
import com.reembolso360.entity.enums.PaymentStatus;
import com.reembolso360.entity.enums.ReimbursementStatus;
import com.reembolso360.exception.BusinessException;
import com.reembolso360.exception.ResourceNotFoundException;
import com.reembolso360.mapper.PaymentOrderMapper;
import com.reembolso360.repository.PaymentOrderRepository;
import com.reembolso360.security.CurrentUserService;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private static final EnumSet<ReimbursementStatus> PAYABLE_STATUSES = EnumSet.of(
            ReimbursementStatus.PAYMENT_PENDING,
            ReimbursementStatus.APPROVED_BY_MANAGER
    );

    private final PaymentOrderRepository paymentOrderRepository;
    private final ReimbursementService reimbursementService;
    private final CurrentUserService currentUserService;
    private final PaymentOrderMapper paymentOrderMapper;
    private final AuditService auditService;

    @Transactional
    public PaymentOrderResponse createPaymentOrder(UUID reimbursementRequestId, CreatePaymentOrderRequest payload) {
        User actor = currentUserService.getCurrentUser();
        ReimbursementRequest request = reimbursementService.getEntityForWorkflow(reimbursementRequestId);

        if (!PAYABLE_STATUSES.contains(request.getStatus())) {
            throw new BusinessException("Somente solicitações aprovadas e pendentes de pagamento podem gerar ordem de pagamento.");
        }

        paymentOrderRepository.findByReimbursementRequestId(reimbursementRequestId)
                .filter(order -> order.getStatus() != PaymentStatus.FAILED)
                .ifPresent(order -> {
                    throw new BusinessException("Já existe uma ordem de pagamento ativa para esta solicitação.");
                });

        ReimbursementStatus previous = request.getStatus();
        request.setStatus(ReimbursementStatus.PAYMENT_PENDING);

        PaymentOrder paymentOrder = PaymentOrder.builder()
                .reimbursementRequest(request)
                .amount(request.getAmount())
                .paymentMethod(payload.paymentMethod())
                .status(PaymentStatus.PENDING)
                .build();

        PaymentOrder saved = paymentOrderRepository.save(paymentOrder);
        auditService.register(request, actor, ApprovalAction.PAYMENT_ORDER_CREATED, previous, request.getStatus(), "Ordem de pagamento criada.");
        log.info("Payment order created: id={} reimbursementId={} actor={}", saved.getId(), request.getId(), actor.getEmail());
        return paymentOrderMapper.toResponse(saved);
    }

    @Transactional
    public PaymentOrderResponse markAsPaid(UUID paymentOrderId) {
        User actor = currentUserService.getCurrentUser();
        PaymentOrder paymentOrder = paymentOrderRepository.findById(paymentOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de pagamento não encontrada."));

        if (paymentOrder.getStatus() == PaymentStatus.PAID) {
            throw new BusinessException("Esta ordem de pagamento já foi concluída.");
        }

        ReimbursementRequest request = paymentOrder.getReimbursementRequest();
        if (request.getStatus() == ReimbursementStatus.REJECTED) {
            throw new BusinessException("Não é permitido pagar uma solicitação rejeitada.");
        }

        ReimbursementStatus previous = request.getStatus();
        paymentOrder.setStatus(PaymentStatus.PAID);
        paymentOrder.setPaidAt(LocalDateTime.now());
        request.setStatus(ReimbursementStatus.PAID);

        auditService.register(request, actor, ApprovalAction.PAYMENT_COMPLETED, previous, request.getStatus(), "Pagamento concluído pelo financeiro.");
        log.info("Payment order paid: id={} reimbursementId={} actor={}", paymentOrder.getId(), request.getId(), actor.getEmail());
        return paymentOrderMapper.toResponse(paymentOrder);
    }

    public List<PaymentOrderResponse> findAll() {
        return paymentOrderRepository.findAll().stream()
                .map(paymentOrderMapper::toResponse)
                .toList();
    }
}
