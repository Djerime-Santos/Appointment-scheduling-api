package com.Agendamento.Agendamento.Consultas.dtos.appointments;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AppointmentRequest(@NotNull
                                 Long serviceId,

                                 @NotNull(message = "A data e hora de início são obrigatórias")
                                 @Future(message = "A data e hora do agendamento devem estar no futuro")
                                 LocalDateTime startAt,

                                 @Size(max = 500, message = "As notas devem ter no máximo 500 caracteres")
                                 String notes) {
}
