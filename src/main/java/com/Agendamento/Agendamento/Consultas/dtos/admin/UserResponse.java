package com.Agendamento.Agendamento.Consultas.dtos.admin;

import com.Agendamento.Agendamento.Consultas.enums.Role;
import com.Agendamento.Agendamento.Consultas.models.User;

public record UserResponse(Long id,
                           String name,
                           String email,
                           Role role,
                           boolean active) {

    public static UserResponse from (User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isActive());
    }
}
