package com.reembolso360.dto.reimbursement;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Comentário opcional para decisões do fluxo de aprovação")
public record ReimbursementDecisionRequest(
        @Schema(example = "Comprovante válido e despesa aderente à política interna.")
        @Size(max = 2000)
        String comment
) {
}
