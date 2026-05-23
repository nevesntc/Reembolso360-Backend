package com.reembolso360.dto.reimbursement;

import com.reembolso360.entity.enums.ReimbursementCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Criação de solicitação de reembolso")
public record CreateReimbursementRequest(
        @Schema(example = "Uber para visita técnica")
        @NotBlank
        @Size(max = 140)
        String title,

        @Schema(example = "Deslocamento até cliente estratégico para implantação assistida.")
        @NotBlank
        @Size(max = 2000)
        String description,

        @Schema(example = "89.90")
        @NotNull
        @Positive
        BigDecimal amount,

        @Schema(example = "UBER")
        @NotNull
        ReimbursementCategory category,

        @Schema(example = "2026-05-20")
        @NotNull
        @PastOrPresent
        LocalDate expenseDate
) {
}
