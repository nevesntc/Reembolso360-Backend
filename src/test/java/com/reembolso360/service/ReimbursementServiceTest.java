package com.reembolso360.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.reembolso360.entity.ReimbursementRequest;
import com.reembolso360.entity.User;
import com.reembolso360.entity.enums.ApprovalAction;
import com.reembolso360.entity.enums.ReimbursementCategory;
import com.reembolso360.entity.enums.ReimbursementStatus;
import com.reembolso360.entity.enums.Role;
import com.reembolso360.exception.BusinessException;
import com.reembolso360.mapper.ApprovalHistoryMapper;
import com.reembolso360.mapper.ReimbursementMapper;
import com.reembolso360.repository.ApprovalHistoryRepository;
import com.reembolso360.repository.ReceiptRepository;
import com.reembolso360.repository.ReimbursementRequestRepository;
import com.reembolso360.security.CurrentUserService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReimbursementServiceTest {

    @Mock
    private ReimbursementRequestRepository reimbursementRequestRepository;
    @Mock
    private ReceiptRepository receiptRepository;
    @Mock
    private ApprovalHistoryRepository approvalHistoryRepository;
    @Mock
    private ReimbursementMapper reimbursementMapper;
    @Mock
    private ApprovalHistoryMapper approvalHistoryMapper;
    @Mock
    private CurrentUserService currentUserService;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private ReimbursementService reimbursementService;

    @Test
    void submitMovesDraftToHrReviewWhenReceiptExists() {
        User employee = user(Role.EMPLOYEE);
        ReimbursementRequest request = reimbursement(employee, BigDecimal.valueOf(120), ReimbursementStatus.DRAFT);

        when(currentUserService.getCurrentUser()).thenReturn(employee);
        when(reimbursementRequestRepository.findById(request.getId())).thenReturn(Optional.of(request));
        when(receiptRepository.existsByReimbursementRequestId(request.getId())).thenReturn(true);

        reimbursementService.submit(request.getId());

        assertThat(request.getStatus()).isEqualTo(ReimbursementStatus.UNDER_HR_REVIEW);
        verify(auditService).register(
                eq(request),
                eq(employee),
                eq(ApprovalAction.SUBMITTED),
                eq(ReimbursementStatus.DRAFT),
                eq(ReimbursementStatus.UNDER_HR_REVIEW),
                anyString()
        );
    }

    @Test
    void submitRequiresReceipt() {
        User employee = user(Role.EMPLOYEE);
        ReimbursementRequest request = reimbursement(employee, BigDecimal.valueOf(120), ReimbursementStatus.DRAFT);

        when(currentUserService.getCurrentUser()).thenReturn(employee);
        when(reimbursementRequestRepository.findById(request.getId())).thenReturn(Optional.of(request));
        when(receiptRepository.existsByReimbursementRequestId(request.getId())).thenReturn(false);

        assertThatThrownBy(() -> reimbursementService.submit(request.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("comprovante");
    }

    @Test
    void hrApproveRoutesHighValueToManagerApproval() {
        User hr = user(Role.HR);
        User employee = user(Role.EMPLOYEE);
        ReimbursementRequest request = reimbursement(employee, BigDecimal.valueOf(350), ReimbursementStatus.UNDER_HR_REVIEW);

        when(currentUserService.getCurrentUser()).thenReturn(hr);
        when(reimbursementRequestRepository.findById(request.getId())).thenReturn(Optional.of(request));

        reimbursementService.hrApprove(request.getId(), null);

        assertThat(request.getStatus()).isEqualTo(ReimbursementStatus.APPROVED_BY_HR);
        verify(auditService).register(
                eq(request),
                eq(hr),
                eq(ApprovalAction.HR_APPROVED),
                eq(ReimbursementStatus.UNDER_HR_REVIEW),
                eq(ReimbursementStatus.APPROVED_BY_HR),
                anyString()
        );
    }

    @Test
    void hrApproveRoutesLowValueDirectlyToPaymentPending() {
        User hr = user(Role.HR);
        User employee = user(Role.EMPLOYEE);
        ReimbursementRequest request = reimbursement(employee, BigDecimal.valueOf(180), ReimbursementStatus.UNDER_HR_REVIEW);

        when(currentUserService.getCurrentUser()).thenReturn(hr);
        when(reimbursementRequestRepository.findById(request.getId())).thenReturn(Optional.of(request));

        reimbursementService.hrApprove(request.getId(), null);

        assertThat(request.getStatus()).isEqualTo(ReimbursementStatus.PAYMENT_PENDING);
        verify(auditService).register(
                eq(request),
                eq(hr),
                eq(ApprovalAction.HR_APPROVED),
                eq(ReimbursementStatus.UNDER_HR_REVIEW),
                eq(ReimbursementStatus.PAYMENT_PENDING),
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

    private ReimbursementRequest reimbursement(User employee, BigDecimal amount, ReimbursementStatus status) {
        return ReimbursementRequest.builder()
                .id(UUID.randomUUID())
                .requester(employee)
                .title("Despesa corporativa")
                .description("Despesa para teste unitário")
                .amount(amount)
                .category(ReimbursementCategory.UBER)
                .status(status)
                .expenseDate(LocalDate.now())
                .build();
    }
}
