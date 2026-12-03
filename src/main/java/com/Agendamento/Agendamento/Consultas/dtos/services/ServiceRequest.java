package com.Agendamento.Agendamento.Consultas.dtos.services;

import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ServiceRequest (
        @NotBlank String name,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String description,

        @NotNull
        @Min(value = 5)
        @Max(480)
        Integer durationMinutes,

        @NotNull
        @DecimalMin(value = "0.00")
        @Digits(integer = 8, fraction = 2, message = "Formato de preço inválido")
        BigDecimal price
) {
}
