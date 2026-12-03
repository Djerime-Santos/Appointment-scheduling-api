package com.Agendamento.Agendamento.Consultas.services;

import com.Agendamento.Agendamento.Consultas.dtos.admin.UserResponse;
import com.Agendamento.Agendamento.Consultas.enums.Role;
import com.Agendamento.Agendamento.Consultas.exceptions.NotFoundException;
import com.Agendamento.Agendamento.Consultas.models.User;
import com.Agendamento.Agendamento.Consultas.repositories.UserRepository;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public User findById (Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Utilizador não encontrado."));
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> listUsers(Role role, Pageable pageable) {
        Page<User> users = (role != null) ? userRepository.findAllByRole(role, pageable) : userRepository.findAll(pageable);
        return users.map(UserResponse::from);
    }

    @Transactional
    public UserResponse updateRole(Long targetUserId, Role newRole){
        User targetUser = findById(targetUserId);
        targetUser.setRole(newRole);
        return UserResponse.from(userRepository.save(targetUser));
    }

    @Transactional
    public UserResponse updateStatus(Long targetUserId, boolean active){
        User targetUser = findById(targetUserId);
        targetUser.setActive(active);
        return UserResponse.from(userRepository.save(targetUser));
    }
}
