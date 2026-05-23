package com.reembolso360.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro de colaborador")
public record RegisterRequest(
        @Schema(example = "Ana Souza")
        @NotBlank
        @Size(max = 120)
        String name,

        @Schema(example = "ana.souza@empresa.com")
        @Email
        @NotBlank
        @Size(max = 180)
        String email,

        @Schema(example = "123456", minLength = 6)
        @NotBlank
        @Size(min = 6, max = 80)
        String password,

        @Schema(example = "Operações")
        @Size(max = 80)
        String department
) {
}
