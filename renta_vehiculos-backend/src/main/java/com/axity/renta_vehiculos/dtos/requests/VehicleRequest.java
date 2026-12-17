package com.axity.renta_vehiculos.dtos.requests;

import java.math.BigDecimal;

import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.VehicleStatus;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VehicleRequest(
    @NotBlank(message = "La placa es obligatoria")
    @Size(max = 20, message = "La placa no debe exceder 20 caracteres")
    String plateNumber,

    @NotBlank(message = "La marca es obligatoria")
    @Size(max = 60)
    String brand,

    @NotBlank(message = "El modelo es obligatorio")
    @Size(max = 60)
    String model,

    @NotNull(message = "El año es obligatorio")
    @Min(value = 1990, message = "El año mínimo permitido es 1990")
    @Max(value = 2100, message = "El año máximo permitido es 2100")
    Integer modelYear,

    @NotBlank(message = "Las características son obligatorias")
    @Size(max = 255)
    String features,

    @NotNull(message = "La categoría es obligatoria")
    Long categoryId,

    @NotNull(message = "La tarifa diaria es obligatoria")
    @DecimalMin(value = "0.01", message = "La tarifa diaria debe ser mayor a 0")
    BigDecimal dailyRate,

    // Opcionales al crear; el servicio asigna AVAILABLE / OPTIMAL por defecto
    VehicleStatus status,
    ConditionStatus conditionStatus
) {}