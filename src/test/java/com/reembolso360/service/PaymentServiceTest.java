package com.reembolso360.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.reembolso360.dto.payment.CreatePaymentOrderRequest;
import com.reembolso360.dto.payment.PaymentOrderResponse;
import com.reembolso360.entity.PaymentOrder;
import com.reembolso360.entity.ReimbursementRequest;
import com.reembolso360.entity.User;
import com.reembolso360.entity.enums.ApprovalAction;
import com.reembolso360.entity.enums.PaymentMethod;
import com.reembolso360.entity.enums.PaymentStatus;
import com.reembolso360.entity.enums.ReimbursementCategory;
import com.reembolso360.entity.enums.ReimbursementStatus;
import com.reembolso360.entity.enums.Role;
import com.reembolso360.exception.BusinessException;
import com.reembolso360.mapper.PaymentOrderMapper;
import com.reembolso360.repository.PaymentOrderRepository;
import com.reembolso360.security.CurrentUserService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentOrderRepository paymentOrderRepository;
    @Mock
    private ReimbursementService reimbursementService;
    @Mock
    private CurrentUserService currentUserService;
    @Mock
    private PaymentOrderMapper paymentOrderMapper;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void createPaymentOrderMovesManagerApprovedRequestToPaymentPending() {
        User finance = user(Role.FINANCE);
        User employee = user(Role.EMPLOYEE);
        ReimbursementRequest request = reimbursement(employee, ReimbursementStatus.APPROVED_BY_MANAGER);
        PaymentOrderResponse response = new PaymentOrderResponse(UUID.randomUUID(), request.getId(), request.getAmount(), PaymentMethod.PIX, PaymentStatus.PENDING, null, LocalDateTime.now());

        when(currentUserService.getCurrentUser()).thenReturn(finance);
        when(reimbursementService.getEntityForWorkflow(request.getId())).thenReturn(request);
        when(paymentOrderRepository.findByReimbursementRequestId(request.getId())).thenReturn(Optional.empty());
        when(paymentOrderRepository.save(any(PaymentOrder.class))).thenAnswer(invocation -> {
            PaymentOrder order = invocation.getArgument(0);
            order.setId(response.id());
            order.setCreatedAt(response.createdAt());
            return order;
        });
        when(paymentOrderMapper.toResponse(any(PaymentOrder.class))).thenReturn(response);

        PaymentOrderResponse result = paymentService.createPaymentOrder(request.getId(), new CreatePaymentOrderRequest(PaymentMethod.PIX));

        assertThat(result.status()).isEqualTo(PaymentStatus.PENDING);
        assertThat(request.getStatus()).isEqualTo(ReimbursementStatus.PAYMENT_PENDING);
        verify(auditService).register(
                eq(request),
                eq(finance),
                eq(ApprovalAction.PAYMENT_ORDER_CREATED),
                eq(ReimbursementStatus.APPROVED_BY_MANAGER),
                eq(ReimbursementStatus.PAYMENT_PENDING),
                anyString()
        );
    }

    @Test
    void createPaymentOrderRejectsRejectedRequest() {
        User finance = user(Role.FINANCE);
        User employee = user(Role.EMPLOYEE);
        ReimbursementRequest request = reimbursement(employee, ReimbursementStatus.REJECTED);

        when(currentUserService.getCurrentUser()).thenReturn(finance);
        when(reimbursementService.getEntityForWorkflow(request.getId())).thenReturn(request);

        assertThatThrownBy(() -> paymentService.createPaymentOrder(request.getId(), new CreatePaymentOrderRequest(PaymentMethod.PIX)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("aprovadas");
    }

    @Test
    void markAsPaidCompletesPaymentAndReimbursement() {
        User finance = user(Role.FINANCE);
        User employee = user(Role.EMPLOYEE);
        ReimbursementRequest request = reimbursement(employee, ReimbursementStatus.PAYMENT_PENDING);
        PaymentOrder paymentOrder = PaymentOrder.builder()
                .id(UUID.randomUUID())
                .reimbursementRequest(request)
                .amount(request.getAmount())
                .paymentMethod(PaymentMethod.PIX)
                .status(PaymentStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
        PaymentOrderResponse response = new PaymentOrderResponse(
                paymentOrder.getId(),
                request.getId(),
                paymentOrder.getAmount(),
                paymentOrder.getPaymentMethod(),
                PaymentStatus.PAID,
                LocalDateTime.now(),
                paymentOrder.getCreatedAt()
        );

        when(currentUserService.getCurrentUser()).thenReturn(finance);
        when(paymentOrderRepository.findById(paymentOrder.getId())).thenReturn(Optional.of(paymentOrder));
        when(paymentOrderMapper.toResponse(paymentOrder)).thenReturn(response);

        PaymentOrderResponse result = paymentService.markAsPaid(paymentOrder.getId());

        assertThat(result.status()).isEqualTo(PaymentStatus.PAID);
        assertThat(paymentOrder.getStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(paymentOrder.getPaidAt()).isNotNull();
        assertThat(request.getStatus()).isEqualTo(ReimbursementStatus.PAID);
        verify(auditService).register(
                eq(request),
                eq(finance),
                eq(ApprovalAction.PAYMENT_COMPLETED),
                eq(ReimbursementStatus.PAYMENT_PENDING),
                eq(ReimbursementStatus.PAID),
                anyString()
        );
    }

    private User user(Role role) {
        return User.builder()
                .id(UUID.randomUUID())
                .name(role.name())
                .email(role.name().toLowerCase() + "@demo.com")
                .password("hashed")
                .role(role)
                .active(true)
                .build();
    }

    private ReimbursementRequest reimbursement(User employee, ReimbursementStatus status) {
        return ReimbursementRequest.builder()
                .id(UUID.randomUUID())
                .requester(employee)
                .title("Treinamento corporativo")
                .description("Inscrição em treinamento")
                .amount(BigDecimal.valueOf(480))
                .category(ReimbursementCategory.TRAINING)
                .status(status)
                .expenseDate(LocalDate.now())
                .build();
    }
}
