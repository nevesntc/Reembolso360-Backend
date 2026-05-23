package com.reembolso360.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.reembolso360.entity.User;
import com.reembolso360.entity.enums.Role;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    @Test
    void generateTokenAcceptsPlainTextSecretWithHyphen() {
        JwtService jwtService = new JwtService(new JwtProperties(
                "reembolso360-super-secret-key-for-demo-use-change-in-production-2026",
                86_400_000
        ));
        User user = User.builder()
                .id(UUID.randomUUID())
                .name("Admin Demo")
                .email("admin@demo.com")
                .password("hashed")
                .role(Role.ADMIN)
                .active(true)
                .build();

        String token = jwtService.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("admin@demo.com");
        assertThat(jwtService.isTokenValid(token, user)).isTrue();
    }
}
