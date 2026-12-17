package com.axity.renta_vehiculos.dtos.responses;

import java.math.BigDecimal;
import java.util.List;

public record RentalsReportResponse(
    long totalRentals,
    BigDecimal totalRevenue,
    String currency,
    List<RentalResponse> rentals
) {}