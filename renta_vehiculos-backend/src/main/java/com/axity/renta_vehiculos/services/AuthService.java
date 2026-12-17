package com.axity.renta_vehiculos.services;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import com.axity.renta_vehiculos.dtos.requests.LoginRequest;
import com.axity.renta_vehiculos.dtos.responses.LoginResponse;
import com.axity.renta_vehiculos.entities.Employee;
import com.axity.renta_vehiculos.exceptions.ResourceNotFoundException;
import com.axity.renta_vehiculos.repositories.EmployeeRepository;
import com.axity.renta_vehiculos.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.employeeNumber().trim(), request.password())
        );

        Employee employee = employeeRepository.findByEmployeeNumber(request.employeeNumber().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado"));

        String token = jwtService.generateToken(employee.getEmployeeNumber(), employee.getRole().name());

        return new LoginResponse(
                token,
                employee.getEmployeeNumber(),
                employee.getFullName(),
                employee.getRole().name()
        );
    }
}