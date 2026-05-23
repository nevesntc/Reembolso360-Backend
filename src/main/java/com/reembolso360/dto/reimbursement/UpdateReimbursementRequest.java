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

@Schema(description = "Atualização de rascunho de reembolso")
public record UpdateReimbursementRequest(
        @Schema(example = "Hospedagem para treinamento")
        @NotBlank
        @Size(max = 140)
        String title,

        @Schema(example = "Hotel utilizado durante treinamento corporativo.")
        @NotBlank
        @Size(max = 2000)
        String description,

        @Schema(example = "420.00")
        @NotNull
        @Positive
        BigDecimal amount,

        @Schema(example = "HOTEL")
        @NotNull
        ReimbursementCategory category,

        @Schema(example = "2026-05-19")
        @NotNull
        @PastOrPresent
        LocalDate expenseDate
) {
}
