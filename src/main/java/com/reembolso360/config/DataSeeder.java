package com.reembolso360.config;

import com.reembolso360.entity.User;
import com.reembolso360.entity.enums.Role;
import com.reembolso360.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private static final String DEFAULT_PASSWORD = "123456";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedUsers() {
        return args -> {
            List<SeedUser> users = List.of(
                    new SeedUser("Beatriz Albuquerque", "admin@demo.com", Role.ADMIN, "Administração Corporativa"),
                    new SeedUser("Lucas Fernandes", "employee@demo.com", Role.EMPLOYEE, "Operações"),
                    new SeedUser("Marina Costa", "hr@demo.com", Role.HR, "Recursos Humanos"),
                    new SeedUser("Rafael Almeida", "manager@demo.com", Role.MANAGER, "Engenharia e Projetos"),
                    new SeedUser("Juliana Rocha", "finance@demo.com", Role.FINANCE, "Controladoria Financeira")
            );

            for (SeedUser seed : users) {
                userRepository.findByEmail(seed.email())
                        .ifPresentOrElse(
                                user -> synchronizeUser(seed, user),
                                () -> createUser(seed)
                        );
            }
        };
    }

    private void synchronizeUser(SeedUser seed, User user) {
        user.setName(seed.name());
        user.setRole(seed.role());
        user.setDepartment(seed.department());
        user.setActive(true);
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        userRepository.save(user);
        log.info("Seed user synchronized: {} ({})", seed.email(), seed.role());
    }

    private void createUser(SeedUser seed) {
        User user = User.builder()
                .name(seed.name())
                .email(seed.email())
                .password(passwordEncoder.encode(DEFAULT_PASSWORD))
                .role(seed.role())
                .department(seed.department())
                .active(true)
                .build();

        userRepository.save(user);
        log.info("Seed user created: {} ({})", seed.email(), seed.role());
    }

    private record SeedUser(String name, String email, Role role, String department) {
    }
}
