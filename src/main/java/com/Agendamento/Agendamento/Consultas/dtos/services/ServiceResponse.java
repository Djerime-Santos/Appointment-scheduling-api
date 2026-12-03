package com.Agendamento.Agendamento.Consultas.dtos.services;

import com.Agendamento.Agendamento.Consultas.models.ServiceOffering;

import java.math.BigDecimal;

public record ServiceResponse(Long id,
                              String name,
                              String description,
                              Integer durationMinutes,
                              BigDecimal price,
                              Long providerId,
                              String providerName,
                              boolean active) {

    public static ServiceResponse from (ServiceOffering service) {
        return new ServiceResponse(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getDurationMinutes(),
                service.getPrice(),
                service.getProvider().getId(),
                service.getProvider().getName(),
                service.isActive()
        );
    }
}
