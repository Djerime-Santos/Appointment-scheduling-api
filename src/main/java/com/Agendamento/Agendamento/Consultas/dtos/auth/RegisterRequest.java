package com.Agendamento.Agendamento.Consultas.dtos.auth;

import com.Agendamento.Agendamento.Consultas.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(@NotBlank(message = "O nome é obrigatório")
                              @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
                              String name,

                              @NotBlank(message = "O email é obrigatório")
                              @Size(max = 150, message = "O email deve ter no máximo 150 caracteres")
                              @Email
                              String email,

                              @NotBlank(message = "O password é obrigatório")
                              @Size(min = 6, max = 100, message = "A palavra-passe deve ter entre 6 e 100 caracteres")
                              String password,

                              @NotNull(message = "O perfil (role) é obrigatório")
                              Role role
) {
}
