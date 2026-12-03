package com.Agendamento.Agendamento.Consultas.dtos.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
                           @NotBlank(message = "O email é obrigatório")
                           @Email
                           String email,

                           @NotBlank(message = "O password é obrigatório")
                           String password) {
}
