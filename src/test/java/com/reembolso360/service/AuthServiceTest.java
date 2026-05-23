package com.reembolso360.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.reembolso360.dto.auth.AuthResponse;
import com.reembolso360.dto.auth.RegisterRequest;
import com.reembolso360.dto.user.UserResponse;
import com.reembolso360.entity.User;
import com.reembolso360.entity.enums.Role;
import com.reembolso360.exception.BusinessException;
import com.reembolso360.mapper.UserMapper;
import com.reembolso360.repository.UserRepository;
import com.reembolso360.security.CurrentUserService;
import com.reembolso360.security.JwtService;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private UserMapper userMapper;
    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerCreatesEmployeeAndReturnsToken() {
        RegisterRequest request = new RegisterRequest("Ana Souza", "ANA@EMPRESA.COM", "123456", "Operações");
        UserResponse response = new UserResponse(UUID.randomUUID(), "Ana Souza", "ana@empresa.com", Role.EMPLOYEE, "Operações", true, LocalDateTime.now());

        when(userRepository.existsByEmail("ana@empresa.com")).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(response.id());
            user.setCreatedAt(response.createdAt());
            return user;
        });
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");
        when(userMapper.toResponse(any(User.class))).thenReturn(response);

        AuthResponse result = authService.register(request);

        assertThat(result.accessToken()).isEqualTo("jwt-token");
        assertThat(result.user().role()).isEqualTo(Role.EMPLOYEE);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getEmail()).isEqualTo("ana@empresa.com");
        assertThat(userCaptor.getValue().getRole()).isEqualTo(Role.EMPLOYEE);
        assertThat(userCaptor.getValue().getPassword()).isEqualTo("hashed-password");
    }

    @Test
    void registerRejectsDuplicatedEmail() {
        RegisterRequest request = new RegisterRequest("Ana Souza", "ana@empresa.com", "123456", "Operações");
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Já existe");
    }
}
