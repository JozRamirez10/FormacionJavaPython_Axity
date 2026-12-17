package com.axity.renta_vehiculos.dtos.responses;

import java.util.List;

public record VehicleAvailabilityReportResponse(
    long totalVehicles,
    long availableCount,
    long rentedCount,
    long unavailableCount,
    List<VehicleResponse> vehicles
) {}
