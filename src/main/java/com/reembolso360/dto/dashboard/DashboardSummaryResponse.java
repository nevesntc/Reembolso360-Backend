package com.reembolso360.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Indicadores executivos do fluxo de reembolsos")
public record DashboardSummaryResponse(
        BigDecimal totalRequested,
        BigDecimal totalApproved,
        BigDecimal totalPaid,
        long pendingQuantity,
        long rejectedQuantity,
        List<CategoryExpenseResponse> expensesByCategory,
        List<MonthlyExpenseResponse> expensesByMonth
) {
}
