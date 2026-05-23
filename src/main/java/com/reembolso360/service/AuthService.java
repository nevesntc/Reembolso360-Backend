package com.reembolso360.service;

import com.reembolso360.dto.auth.AuthResponse;
import com.reembolso360.dto.auth.LoginRequest;
import com.reembolso360.dto.auth.RegisterRequest;
import com.reembolso360.dto.user.UserResponse;
import com.reembolso360.entity.User;
import com.reembolso360.entity.enums.Role;
import com.reembolso360.exception.BusinessException;
import com.reembolso360.mapper.UserMapper;
import com.reembolso360.repository.UserRepository;
import com.reembolso360.security.CurrentUserService;
import com.reembolso360.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final CurrentUserService currentUserService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessException("Já existe um usuário cadastrado com este e-mail.");
        }

        User user = User.builder()
                .name(request.name())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.EMPLOYEE)
                .department(request.department())
                .active(true)
                .build();

        User saved = userRepository.save(user);
        log.info("New employee registered: {}", saved.getEmail());
        return buildAuthResponse(saved);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password())
        );

        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new BusinessException("Usuário não encontrado."));

        return buildAuthResponse(user);
    }

    public UserResponse me() {
        return userMapper.toResponse(currentUserService.getCurrentUser());
    }

    private AuthResponse buildAuthResponse(User user) {
        return new AuthResponse("Bearer", jwtService.generateToken(user), userMapper.toResponse(user));
    }
}
