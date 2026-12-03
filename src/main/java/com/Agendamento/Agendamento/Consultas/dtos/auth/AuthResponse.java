package com.Agendamento.Agendamento.Consultas.dtos.auth;

import com.Agendamento.Agendamento.Consultas.enums.Role;
import com.Agendamento.Agendamento.Consultas.models.User;

public record AuthResponse(String token,
                           Long userId,
                           String name,
                           String email,
                           Role role) {

    public static AuthResponse from(User user, String token){
        return new AuthResponse(
                token,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole());
    }
}
