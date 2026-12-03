package com.Agendamento.Agendamento.Consultas.dtos.admin;

import com.Agendamento.Agendamento.Consultas.enums.Role;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(@NotNull Role role) {
}
