package com.Agendamento.Agendamento.Consultas.dtos.appointments;

import com.Agendamento.Agendamento.Consultas.enums.AppointmentStatus;
import com.Agendamento.Agendamento.Consultas.models.Appointment;

import java.time.LocalDateTime;


public record AppointmentResponse(Long id,
                                  Long clientId,
                                  String clientName,
                                  Long providerId,
                                  String providerName,
                                  Long serviceId,
                                  String serviceName,
                                  LocalDateTime startAt,
                                  LocalDateTime endAt,
                                  AppointmentStatus status,
                                  String notes) {

    public static AppointmentResponse from (Appointment ap) {
        return new AppointmentResponse(
                ap.getId(),
                ap.getClient().getId(),
                ap.getClient().getName(),
                ap.getProvider().getId(),
                ap.getProvider().getName(),
                ap.getService().getId(),
                ap.getService().getName(),
                ap.getStartAt(),
                ap.getEndAt(),
                ap.getStatus(),
                ap.getNotes()
        );
    }
}
