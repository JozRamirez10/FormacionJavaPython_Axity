package com.axity.renta_vehiculos.dtos.responses;

public record LoginResponse(
    String token,
    String employeeNumber,
    String fullName,
    String role
) {}