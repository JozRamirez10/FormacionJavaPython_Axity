package com.axity.renta_vehiculos.dtos.responses;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.axity.renta_vehiculos.enums.ConditionStatus;
import com.axity.renta_vehiculos.enums.RentalStatus;

public record RentalResponse(
    Long id,
    Long clientId,
    String clientName,
    Long vehicleId,
    String vehiclePlate,
    String vehicleInfo,
    Long employeeId,
    String employeeName,
    LocalDate startDate,
    LocalDate endDate,
    LocalDate returnDate,
    BigDecimal dailyRate,
    BigDecimal totalAmount,
    ConditionStatus initialCondition,
    ConditionStatus returnCondition,
    RentalStatus status
) {}

