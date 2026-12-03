package com.Agendamento.Agendamento.Consultas.dtos.appointments;

import com.Agendamento.Agendamento.Consultas.enums.AppointmentStatus;
import jakarta.validation.constraints.NotNull;

public record AppointmentStatusRequest(@NotNull AppointmentStatus status) {
}
