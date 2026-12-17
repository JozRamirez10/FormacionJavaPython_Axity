package com.axity.renta_vehiculos.dtos.responses;

import java.util.List;

public record ActiveRentalsReportResponse(
    long activeCount,
    List<RentalResponse> rentals
) {}