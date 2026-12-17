package com.axity.renta_vehiculos.dtos.requests;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "El número de empleado es obligatorio")
    String employeeNumber,

    @NotBlank(message = "La contraseña es obligatoria")
    String password
) {}