package com.axity.renta_vehiculos.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import io.jsonwebtoken.ExpiredJwtException;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails employeeUser;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", "renta-vehiculos-clave-secreta-jwt-2026-axity-segura");
        ReflectionTestUtils.setField(jwtService, "expirationMs", 3600000L);

        employeeUser = User.builder()
                .username("EMP-001")
                .password("encoded")
                .roles("EMPLOYEE")
                .build();
    }

    @Test
    void generateToken_debeExtraerEmpleadoYValidarCorrectamente() {
        String token = jwtService.generateToken("EMP-001", "EMPLOYEE");

        assertEquals("EMP-001", jwtService.extractEmployeeNumber(token));
        assertTrue(jwtService.isTokenValid(token, employeeUser));
    }

    @Test
    void isTokenValid_debeRetornarFalseSiNoCoincideElUsuario() {
        String token = jwtService.generateToken("EMP-002", "EMPLOYEE");

        assertFalse(jwtService.isTokenValid(token, employeeUser));
    }

    @Test
    void isTokenValid_debeFallarConTokenExpirado() {
        ReflectionTestUtils.setField(jwtService, "expirationMs", -1000L);
        String expiredToken = jwtService.generateToken("EMP-001", "EMPLOYEE");

        assertThrows(ExpiredJwtException.class, () -> jwtService.isTokenValid(expiredToken, employeeUser));
    }
}