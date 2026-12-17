package com.axity.renta_vehiculos.dtos.responses;

import java.time.LocalDate;

public record ClientResponse(
    Long id,
    String fullName,
    String address,
    LocalDate birthDate,
    String phoneNumber
) {}