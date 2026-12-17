package com.axity.renta_vehiculos.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import com.axity.renta_vehiculos.dtos.requests.LoginRequest;
import com.axity.renta_vehiculos.dtos.responses.LoginResponse;
import com.axity.renta_vehiculos.entities.Employee;
import com.axity.renta_vehiculos.enums.Role;
import com.axity.renta_vehiculos.exceptions.ResourceNotFoundException;
import com.axity.renta_vehiculos.repositories.EmployeeRepository;
import com.axity.renta_vehiculos.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void login_conCredencialesValidasDebeRetornarTokenYDatosDelEmpleado() {
        Employee employee = Employee.builder()
                .id(1L)
                .employeeNumber("EMP-001")
                .fullName("Carlos Mendoza López")
                .birthDate(LocalDate.of(1993, 5, 14))
                .phoneNumber("5512345678")
                .passwordHash("encoded")
                .role(Role.EMPLOYEE)
                .build();

        LoginRequest request = new LoginRequest(" EMP-001 ", "Empleado123!");

        when(employeeRepository.findByEmployeeNumber("EMP-001")).thenReturn(Optional.of(employee));
        when(jwtService.generateToken("EMP-001", "EMPLOYEE")).thenReturn("jwt-token-valido");

        LoginResponse response = authService.login(request);

        assertEquals("jwt-token-valido", response.token());
        assertEquals("EMP-001", response.employeeNumber());
        assertEquals("Carlos Mendoza López", response.fullName());
        assertEquals("EMPLOYEE", response.role());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void login_conCredencialesIncorrectasDebeLanzarBadCredentialsException() {
        LoginRequest request = new LoginRequest("EMP-001", "clave-mala");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciales inválidas"));

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
        verify(jwtService, never()).generateToken(any(), any());
    }

    @Test
    void login_cuandoEmpleadoNoExisteDebeLanzarResourceNotFoundException() {
        LoginRequest request = new LoginRequest("EMP-999", "Empleado123!");

        when(employeeRepository.findByEmployeeNumber("EMP-999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.login(request));
        verify(jwtService, never()).generateToken(any(), any());
    }
}