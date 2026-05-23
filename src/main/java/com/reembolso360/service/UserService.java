package com.reembolso360.service;

import com.reembolso360.dto.user.UpdateUserStatusRequest;
import com.reembolso360.dto.user.UserResponse;
import com.reembolso360.entity.User;
import com.reembolso360.exception.ResourceNotFoundException;
import com.reembolso360.mapper.UserMapper;
import com.reembolso360.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }

    public UserResponse findById(UUID id) {
        return userMapper.toResponse(getById(id));
    }

    @Transactional
    public UserResponse updateStatus(UUID id, UpdateUserStatusRequest request) {
        User user = getById(id);
        user.setActive(request.active());
        log.info("User status updated: {} active={}", user.getEmail(), user.isActive());
        return userMapper.toResponse(user);
    }

    private User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
    }
}
