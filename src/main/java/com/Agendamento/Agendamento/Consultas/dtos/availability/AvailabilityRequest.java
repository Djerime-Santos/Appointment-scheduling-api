package com.Agendamento.Agendamento.Consultas.dtos.availability;

import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record AvailabilityRequest(Long serviceId,
                                  @NotNull DayOfWeek dayOfWeek,
                                  @NotNull LocalTime startTime,
                                  @NotNull LocalTime endTime) {
}
