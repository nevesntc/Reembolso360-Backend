package com.reembolso360.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Alteração de status do usuário")
public record UpdateUserStatusRequest(
        @Schema(example = "true")
        @NotNull
        Boolean active
) {
}
