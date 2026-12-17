package com.axity.renta_vehiculos.dtos.requests;

import java.time.LocalDate;

import com.axity.renta_vehiculos.enums.ConditionStatus;

import jakarta.validation.constraints.NotNull;

public record ReturnRentalRequest(
    @NotNull(message = "La fecha de devolución es obligatoria")
    LocalDate returnDate,

    @NotNull(message = "El estado del vehículo al devolver es obligatorio")
    ConditionStatus returnCondition
) {}

