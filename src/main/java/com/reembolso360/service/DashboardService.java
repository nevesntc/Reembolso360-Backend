package com.reembolso360.service;

import com.reembolso360.dto.dashboard.CategoryExpenseResponse;
import com.reembolso360.dto.dashboard.DashboardSummaryResponse;
import com.reembolso360.dto.dashboard.MonthlyExpenseResponse;
import com.reembolso360.entity.PaymentOrder;
import com.reembolso360.entity.ReimbursementRequest;
import com.reembolso360.entity.enums.PaymentStatus;
import com.reembolso360.entity.enums.ReimbursementCategory;
import com.reembolso360.entity.enums.ReimbursementStatus;
import com.reembolso360.repository.PaymentOrderRepository;
import com.reembolso360.repository.ReimbursementRequestRepository;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private static final EnumSet<ReimbursementStatus> APPROVED_STATUSES = EnumSet.of(
            ReimbursementStatus.APPROVED_BY_HR,
            ReimbursementStatus.APPROVED_BY_MANAGER,
            ReimbursementStatus.PAYMENT_PENDING,
            ReimbursementStatus.PAID
    );

    private static final EnumSet<ReimbursementStatus> PENDING_STATUSES = EnumSet.of(
            ReimbursementStatus.UNDER_HR_REVIEW,
            ReimbursementStatus.APPROVED_BY_HR,
            ReimbursementStatus.APPROVED_BY_MANAGER,
            ReimbursementStatus.PAYMENT_PENDING
    );

    private final ReimbursementRequestRepository reimbursementRequestRepository;
    private final PaymentOrderRepository paymentOrderRepository;

    public DashboardSummaryResponse summary() {
        List<ReimbursementRequest> requests = reimbursementRequestRepository.findAll();
        List<PaymentOrder> paymentOrders = paymentOrderRepository.findAll();

        BigDecimal totalRequested = requests.stream()
                .filter(request -> request.getStatus() != ReimbursementStatus.CANCELLED)
                .map(ReimbursementRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalApproved = requests.stream()
                .filter(request -> APPROVED_STATUSES.contains(request.getStatus()))
                .map(ReimbursementRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaid = paymentOrders.stream()
                .filter(order -> order.getStatus() == PaymentStatus.PAID)
                .map(PaymentOrder::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long pendingQuantity = requests.stream()
                .filter(request -> PENDING_STATUSES.contains(request.getStatus()))
                .count();

        long rejectedQuantity = requests.stream()
                .filter(request -> request.getStatus() == ReimbursementStatus.REJECTED)
                .count();

        return new DashboardSummaryResponse(
                totalRequested,
                totalApproved,
                totalPaid,
                pendingQuantity,
                rejectedQuantity,
                expensesByCategory(requests),
                expensesByMonth(requests)
        );
    }

    private List<CategoryExpenseResponse> expensesByCategory(List<ReimbursementRequest> requests) {
        Map<ReimbursementCategory, BigDecimal> totals = new EnumMap<>(ReimbursementCategory.class);
        requests.stream()
                .filter(this::isRelevantExpense)
                .forEach(request -> totals.merge(request.getCategory(), request.getAmount(), BigDecimal::add));

        return totals.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(Enum::name)))
                .map(entry -> new CategoryExpenseResponse(entry.getKey(), entry.getValue()))
                .toList();
    }

    private List<MonthlyExpenseResponse> expensesByMonth(List<ReimbursementRequest> requests) {
        Map<String, BigDecimal> totals = new TreeMap<>();
        requests.stream()
                .filter(this::isRelevantExpense)
                .forEach(request -> {
                    String month = YearMonth.from(request.getExpenseDate()).toString();
                    totals.merge(month, request.getAmount(), BigDecimal::add);
                });

        return totals.entrySet().stream()
                .map(entry -> new MonthlyExpenseResponse(entry.getKey(), entry.getValue()))
                .toList();
    }

    private boolean isRelevantExpense(ReimbursementRequest request) {
        return request.getStatus() != ReimbursementStatus.REJECTED
                && request.getStatus() != ReimbursementStatus.CANCELLED;
    }
}
