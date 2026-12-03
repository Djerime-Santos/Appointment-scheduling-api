package com.Agendamento.Agendamento.Consultas.dtos.availability;

import com.Agendamento.Agendamento.Consultas.models.AvailabilitySlot;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record AvailabilityResponse(Long id,
                                   Long providerId,
                                   DayOfWeek dayOfWeek,
                                   LocalTime startDate,
                                   LocalTime endDate,
                                   boolean active) {

    public static AvailabilityResponse from (AvailabilitySlot slot) {
        return new AvailabilityResponse(
                slot.getId(),
                slot.getProvider().getId(),
                slot.getDayOfWeek(),
                slot.getStartTime(),
                slot.getEndTime(),
                slot.isActive());
    }
}
