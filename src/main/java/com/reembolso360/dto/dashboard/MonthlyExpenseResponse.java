package com.reembolso360.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Total de despesas por mês")
public record MonthlyExpenseResponse(
        @Schema(example = "2026-05")
        String month,
        BigDecimal total
) {
}
