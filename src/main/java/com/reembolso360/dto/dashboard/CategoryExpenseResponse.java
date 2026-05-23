package com.reembolso360.dto.dashboard;

import com.reembolso360.entity.enums.ReimbursementCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Total de despesas por categoria")
public record CategoryExpenseResponse(
        ReimbursementCategory category,
        BigDecimal total
) {
}
