package com.axity.renta_vehiculos.dtos.responses;

import java.math.BigDecimal;

import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.VehicleStatus;

public record VehicleResponse(
    Long id,
    String plateNumber,
    String brand,
    String model,
    Integer modelYear,
    String features,
    Long categoryId,
    String categoryName,
    BigDecimal dailyRate,
    VehicleStatus status,
    ConditionStatus conditionStatus
) {}

