package com.reembolso360.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais de autenticação")
public record LoginRequest(
        @Schema(example = "admin@demo.com")
        @Email
        @NotBlank
        String email,

        @Schema(example = "123456")
        @NotBlank
        String password
) {
}
