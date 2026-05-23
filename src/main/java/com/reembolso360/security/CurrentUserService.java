package com.reembolso360.security;

import com.reembolso360.entity.User;
import com.reembolso360.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            throw new BusinessException("Usuário autenticado não encontrado no contexto de segurança.");
        }
        return user;
    }
}
