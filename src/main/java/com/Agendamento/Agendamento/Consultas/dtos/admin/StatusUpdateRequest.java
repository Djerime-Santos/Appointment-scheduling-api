package com.Agendamento.Agendamento.Consultas.dtos.admin;

import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull Boolean active) {
}
