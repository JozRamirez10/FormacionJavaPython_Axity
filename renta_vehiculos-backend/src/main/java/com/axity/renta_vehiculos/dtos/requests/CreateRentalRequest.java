package com.axity.renta_vehiculos.dtos.requests;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record CreateRentalRequest(
    @NotNull(message = "El cliente es obligatorio")
    Long clientId,

    @NotNull(message = "El vehículo es obligatorio")
    Long vehicleId,

    @NotNull(message = "La fecha de inicio es obligatoria")
    LocalDate startDate,

    @NotNull(message = "La fecha de fin es obligatoria")
    LocalDate endDate
) {}

