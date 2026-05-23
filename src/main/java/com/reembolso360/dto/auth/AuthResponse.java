package com.reembolso360.dto.auth;

import com.reembolso360.dto.user.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta de autenticação JWT")
public record AuthResponse(
        @Schema(example = "Bearer")
        String tokenType,

        @Schema(example = "eyJhbGciOiJIUzI1NiJ9...")
        String accessToken,

        UserResponse user
) {
}
