package com.reembolso360.dto.user;

import com.reembolso360.entity.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representação pública de usuário")
public record UserResponse(
        UUID id,
        String name,
        String email,
        Role role,
        String department,
        boolean active,
        LocalDateTime createdAt
) {
}
